package dungeonforge.commands;

import dungeonforge.core.Combat;
import dungeonforge.core.Room;
import dungeonforge.events.GameEvent;
import dungeonforge.core.DungeonLevel;
import dungeonforge.events.EventType;

/** WEEK 7 -- COMMAND. */
public class MoveCommand extends AbstractCommand {

    private final String direction;

    public MoveCommand(GameContext ctx, String direction) {
        super(ctx, direction);
        this.direction = direction.toLowerCase();
    }

    @Override
    protected boolean doExecute() {
        Room next = room().getExit(direction);
        if (next == null) {
            bus().message("There is no way " + direction + ".");
            return false;
        }

        DungeonLevel previousLevel = ctx.getWorld().levelContaining(room());

        ctx.setCurrentRoom(next);
        Combat.restAfterRoom(player());
        bus().publish(GameEvent.message("You go " + direction + "."));

        DungeonLevel enteredLevel = ctx.getWorld().levelContaining(next);
        if (previousLevel.getDepth() != enteredLevel.getDepth()) {
            bus().publish(GameEvent.of(EventType.LEVEL_ENTERED,
                    "depth", enteredLevel.getDepth(),
                    "theme", enteredLevel.getThemeName()));
        }

        return true;
    }

    @Override public String getDescription() { return direction; }
}
