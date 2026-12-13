package dungeonforge.gui;

import dungeonforge.core.Room;
import dungeonforge.events.CombatLog;
import dungeonforge.events.EventType;
import dungeonforge.events.GameEvent;
import dungeonforge.events.GameEventListener;
import dungeonforge.session.GameSession;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

/** Observer: exposes read-only properties, without owning any game actions or widgets. */
public final class GameViewModel implements GameEventListener {
    private static final Set<String> DIRECTIONS = Set.of("north", "south", "east", "west", "down");

    private final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper location = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper mode = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper stats = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper gear = new ReadOnlyStringWrapper("");
    private final ReadOnlyStringWrapper outcome = new ReadOnlyStringWrapper("");
    private final ReadOnlyIntegerWrapper hp = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper maxHp = new ReadOnlyIntegerWrapper();
    private final ReadOnlyBooleanWrapper over = new ReadOnlyBooleanWrapper();
    private final ReadOnlyBooleanWrapper running = new ReadOnlyBooleanWrapper();
    private final ReadOnlyObjectWrapper<MapSnapshot> map = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyObjectWrapper<PackNode> pack = new ReadOnlyObjectWrapper<>();
    private final ObservableList<String> log = FXCollections.observableArrayList();
    private final ObservableList<String> actions = FXCollections.observableArrayList();
    private final ObservableList<String> readOnlyLog = FXCollections.unmodifiableObservableList(log);
    private final ObservableList<String> readOnlyActions = FXCollections.unmodifiableObservableList(actions);
    private final DoubleBinding hpFraction = Bindings.createDoubleBinding(
            () -> maxHp.get() == 0 ? 0.0 : (double) hp.get() / maxHp.get(), hp, maxHp);
    private final Set<Room> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    private final CombatLog formatter = new CombatLog(1);
    private GameSession session;
    private int refreshCount;

    /** May be called after session startup; seeds the log with everything already printed. */
    public void watch(GameSession next) {
        Objects.requireNonNull(next, "session");
        if (session != next) {
            if (session != null) session.getBus().unsubscribe(this);
            seen.clear();
        }
        session = next;
        session.getBus().subscribe(this); // EventBus ignores duplicate subscriptions.
        formatter.clear();
        log.setAll(session.transcript());
        pull();
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event.getType() == EventType.ROOM_CLEARED) return;
        formatter.onEvent(event);
        log.addAll(formatter.getLines());
        formatter.clear();
        if (event.getType() == EventType.TURN_ENDED && session != null) pull();
    }

    private void pull() {
        var ctx = session.getContext();
        var player = session.getPlayer();
        Room current = ctx.getCurrentRoom();
        var level = session.getWorld().levelContaining(current);
        seen.add(current);
        title.set("DungeonForge — " + player.getName());
        location.set("Level " + level.getDepth() + ": " + level.getThemeName() + " — " + current.getId());
        mode.set(ctx.isWon() ? "Victory" : ctx.getState().name());
        stats.set("HP " + player.getHp() + "/" + player.getMaxHp()
                + "  ATK " + player.getAttackPower() + "  DEF " + player.getDefense()
                + "  Gold " + player.getGold() + "  XP " + player.getXp());
        gear.set((player.getEquippedWeapon() == null ? "Unarmed" : player.getEquippedWeapon().describe())
                + " | " + (player.getWornArmor() == null ? "No armor" : player.getWornArmor().describe())
                + String.format(" | Carry %.1f/%.1fkg", player.carriedWeight(), player.carryCapacity()));
        hp.set(player.getHp());
        maxHp.set(player.getMaxHp());
        over.set(ctx.getState().isTerminal());
        running.set(session.isRunning());
        outcome.set(ctx.isWon() ? "won" : !player.isAlive() ? "died" : over.get() ? "left" : "");
        var nextActions = ctx.allowedVerbs().stream().filter(v -> !DIRECTIONS.contains(v)).toList();
        if (!actions.equals(nextActions)) actions.setAll(nextActions);
        MapSnapshot nextMap = MapSnapshot.of(level, current, seen, ctx.allowedVerbs());
        if (!nextMap.equals(map.get())) map.set(nextMap);
        PackNode nextPack = PackNode.of(player);
        if (!nextPack.equals(pack.get())) pack.set(nextPack);
        refreshCount++;
    }

    public int refreshCount() { return refreshCount; }
    public ReadOnlyStringProperty titleProperty() { return title.getReadOnlyProperty(); }
    public ReadOnlyStringProperty locationProperty() { return location.getReadOnlyProperty(); }
    public ReadOnlyStringProperty modeProperty() { return mode.getReadOnlyProperty(); }
    public ReadOnlyStringProperty statsProperty() { return stats.getReadOnlyProperty(); }
    public ReadOnlyStringProperty gearProperty() { return gear.getReadOnlyProperty(); }
    public ReadOnlyStringProperty outcomeProperty() { return outcome.getReadOnlyProperty(); }
    public ReadOnlyIntegerProperty hpProperty() { return hp.getReadOnlyProperty(); }
    public ReadOnlyIntegerProperty maxHpProperty() { return maxHp.getReadOnlyProperty(); }
    public ReadOnlyBooleanProperty overProperty() { return over.getReadOnlyProperty(); }
    public ReadOnlyBooleanProperty runningProperty() { return running.getReadOnlyProperty(); }
    public ReadOnlyObjectProperty<MapSnapshot> mapProperty() { return map.getReadOnlyProperty(); }
    public ReadOnlyObjectProperty<PackNode> packProperty() { return pack.getReadOnlyProperty(); }
    public DoubleBinding hpFractionBinding() { return hpFraction; }
    public ObservableList<String> getLog() { return readOnlyLog; }
    public ObservableList<String> getActions() { return readOnlyActions; }
}
