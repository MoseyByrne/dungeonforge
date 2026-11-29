package dungeonforge;

import dungeonforge.core.Player;
import dungeonforge.events.DamageMeter;
import dungeonforge.events.EventBus;
import dungeonforge.events.GameEvent;

import dungeonforge.events.EventType;
import dungeonforge.items.EnchantmentRegistry;

import dungeonforge.config.GameConfig;
import dungeonforge.config.RandomSource;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class CarryOverTest {

    @BeforeEach
    void resetConfigurationAndRandomness() {
        GameConfig.resetForTests();
        RandomSource.resetForTests();
    }

    @Test
    void uppercaseEnchantmentIsRecognised() {
        assertTrue(EnchantmentRegistry.isKnown("FLAMING"));
    }

    @Test
    void correctlySpelledMonsterStateEventExists() {
        assertDoesNotThrow(
                () -> EventType.valueOf("MONSTER_STATE_CHANGED"));
    }

    @Test
    void mixedCaseAndSpacesAreRecognisedAndApplied() {
        String[] inputs = {"FLAMING", "  frost  ", "Vampiric"};
        String[] names = {
                "Flaming Iron Sword",
                "Frost Iron Sword",
                "Vampiric Iron Sword"
        };

        for (int i = 0; i < inputs.length; i++) {
            assertTrue(EnchantmentRegistry.isKnown(inputs[i]));

            var sword = new dungeonforge.items.BasicWeapon(
                    "Iron Sword", 2.0, 20, 8);
            var enchanted = EnchantmentRegistry.apply(inputs[i], sword);

            assertEquals(names[i], enchanted.getName());
        }
    }

    @Test
    void unknownEnchantmentIsStillRefused() {
        assertFalse(EnchantmentRegistry.isKnown("  UNKNOWN  "));

        var sword = new dungeonforge.items.BasicWeapon(
                "Iron Sword", 2.0, 20, 8);

        assertThrows(IllegalArgumentException.class,
                () -> EnchantmentRegistry.apply("  UNKNOWN  ", sword));
    }

    @Test
    void noEventNameContainsTheMisspelling() {
        for (EventType type : EventType.values()) {
            assertFalse(type.name().contains("SATE"), type.name());
        }
    }

    @Test
    void damageMeterUsesThePlayersCurrentMaximum() {
        Player player = new Player("Tester");
        EventBus bus = new EventBus();
        List<String> warnings = new ArrayList<>();

        bus.subscribe(event -> {
            if (event.getType() == EventType.MESSAGE
                    && event.getString("text").contains("DANGER")) {
                warnings.add(event.getString("text"));
            }
        });
        bus.subscribe(new DamageMeter(bus, player, 0.25));

        int originalMax = player.getMaxHp();
        player.setHp(originalMax * 3 / 8);

        // Above the original quarter: no warning yet.
        bus.publish(GameEvent.of(EventType.DAMAGE_TAKEN));
        assertTrue(warnings.isEmpty());

        // Change the maximum after the meter has already been constructed.
        player.setMaxHp(originalMax * 2);

        // The same HP is now below a quarter of the new maximum.
        bus.publish(GameEvent.of(EventType.DAMAGE_TAKEN));
        assertEquals(1, warnings.size(),
                "The warning must use the player's current maximum HP");

        // The meter should still warn only once.
        bus.publish(GameEvent.of(EventType.DAMAGE_TAKEN));
        assertEquals(1, warnings.size());
    }

    @Test
    void raisingMaximumHpDoesNotHealThePlayer() {
        Player player = new Player("Tester");
        player.setHp(30);

        player.setMaxHp(160);

        assertEquals(160, player.getMaxHp());
        assertEquals(30, player.getHp());
    }

    @Test
    void loweringMaximumHpClampsCurrentHpAndMaximumStaysPositive() {
        Player player = new Player("Tester");
        player.setMaxHp(100);
        player.setHp(90);

        player.setMaxHp(40);
        assertEquals(40, player.getMaxHp());
        assertEquals(40, player.getHp());

        player.setMaxHp(0);
        assertEquals(1, player.getMaxHp());
        assertEquals(1, player.getHp());

        player.setHp(0);
        player.setMaxHp(-10);
        assertEquals(1, player.getMaxHp());
        assertEquals(0, player.getHp());
    }

    // ===================== US-10.4 : the Sprint 10 carry-over =====================

    /** Collects every event of one type, so a test can count them instead of reading prose. */
    private static List<GameEvent> record(dungeonforge.session.GameSession s, EventType type) {
        List<GameEvent> seen = new ArrayList<>();
        s.getBus().subscribe(e -> { if (e.getType() == type) seen.add(e); });
        return seen;
    }

    /** Puts the player in the last room of a level with nothing alive in it, facing the stairs. */
    private static void standAtStairs(dungeonforge.session.GameSession s, int levelIndex) {
        List<dungeonforge.core.Room> rooms = s.getWorld().getLevels().get(levelIndex).getRooms();
        dungeonforge.core.Room last = rooms.get(rooms.size() - 1);
        last.getMonsters().clear();
        s.getContext().setCurrentRoom(last);
        s.getContext().syncState();
    }

    @Test
    void goingDownAStaircasePublishesLevelEnteredWithTheNewDepthAndTheme() {
        for (long seed : new long[] {1L, 7L, 20260818L}) {
            RandomSource.getInstance().reseed(seed);
            dungeonforge.session.GameSession s = dungeonforge.session.GameSession.start("Tester");
            List<GameEvent> seen = record(s, EventType.LEVEL_ENTERED);
            standAtStairs(s, 0);
            s.runLine("down");
            assertEquals(1, seen.size(), "seed " + seed + ": one staircase, one event");
            assertEquals(2, seen.get(0).getInt("depth"));
            assertEquals(s.getWorld().getLevels().get(1).getThemeName(), seen.get(0).getString("theme"));
        }
    }

    @Test
    void movingWithinALevelPublishesNoLevelEntered() {
        dungeonforge.session.GameSession s = dungeonforge.session.GameSession.start("Tester");
        List<GameEvent> seen = record(s, EventType.LEVEL_ENTERED);
        String way = s.getContext().getCurrentRoom().getExits().keySet().iterator().next();
        s.runLine(way);
        assertEquals(0, seen.size(), "a doorway is not a staircase");
    }

    @Test
    void reachingLevelThreeUnlocksTheAchievementThatWasUnreachable() {
        dungeonforge.session.GameSession s = dungeonforge.session.GameSession.start("Tester");
        standAtStairs(s, 0);
        s.runLine("down");
        s.runLine("quests");
        assertFalse(String.join("\n", s.transcript()).contains("Deep Delver"), "level 2 is not deep");
        standAtStairs(s, 1);
        s.runLine("down");
        assertTrue(String.join("\n", s.transcript()).contains("Deep Delver"),
                "the achievement name is in AchievementSystem and has been since Week 5");
    }

    @Test
    void anItemTooHeavyToTakeStaysWhereItWas() {
        dungeonforge.session.GameSession s = dungeonforge.session.GameSession.start("Tester");
        dungeonforge.core.Room here = s.getContext().getCurrentRoom();
        dungeonforge.items.Armor anvil = new dungeonforge.items.Armor("Test Anvil", 99.0, 5, 1);
        dungeonforge.items.Chest crate = new dungeonforge.items.Chest("Test Crate");
        dungeonforge.items.Armor ingot = new dungeonforge.items.Armor("Test Ingot", 99.0, 5, 1);
        crate.add(ingot);
        here.addItem(anvil);
        here.addItem(crate);
        s.runLine("take test anvil");
        assertNull(s.getPlayer().findItem("test anvil"), "99kg does not fit in a 60kg pack");
        assertTrue(here.getFloorItems().contains(anvil), "and a refusal must not destroy the item");
        s.runLine("take test ingot");
        assertNull(s.getPlayer().findItem("test ingot"));
        assertTrue(crate.getContents().contains(ingot), "the same holds for something inside a chest");
    }

    @Test
    void gameWorldNoLongerCarriesTheDeadCopyOfPopulatorFor() throws Exception {
        for (java.lang.reflect.Method m : dungeonforge.core.GameWorld.class.getDeclaredMethods()) {
            assertNotEquals("populatorFor", m.getName(),
                    "LevelGenerator owns that choice since Week 10; this copy had no caller");
        }
    }
}