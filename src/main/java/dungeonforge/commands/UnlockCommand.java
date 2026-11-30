package dungeonforge.commands;

import dungeonforge.items.Item;
import dungeonforge.items.Key;
import dungeonforge.items.LockedChest;

/** Unlocks a matching chest on the floor using a carried key. */
public class UnlockCommand extends AbstractCommand {

    public UnlockCommand(GameContext ctx, String args) {
        super(ctx, args);
    }

    @Override
    protected boolean doExecute() {
        LockedChest target = null;

        for (Item item : room().getFloorItems()) {
            if (item instanceof LockedChest chest
                    && chest.isLocked()
                    && matches(chest)) {
                target = chest;
                break;
            }
        }

        if (target == null) {
            bus().message("There is nothing locked here.");
            return false;
        }

        for (Item item : player().getInventory()) {
            if (item instanceof Key key && target.unlock(key)) {
                bus().message("The " + key.getName() + " turns. "
                        + target.getName() + " opens.");
                return true;
            }
        }

        bus().message("You have no key that fits the "
                + target.getName() + ".");
        return false;
    }

    private boolean matches(Item item) {
        return args.isBlank()
                || item.getName().toLowerCase().contains(args.toLowerCase());
    }

    @Override
    public String getDescription() {
        return ("unlock " + args).trim();
    }
}