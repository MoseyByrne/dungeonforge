package dungeonforge.commands;

import dungeonforge.factory.BossRoomPopulator;
import dungeonforge.items.Item;
import dungeonforge.items.Key;
import dungeonforge.items.LockedChest;

import java.util.List;

/** Unlocks a matching chest on the floor or in the pack using a carried key. */
public class UnlockCommand extends AbstractCommand {

    public UnlockCommand(GameContext ctx, String args) {
        super(ctx, args);
    }

    @Override
    protected boolean doExecute() {
        LockedChest target = findLockedChest(room().getFloorItems());
        if (target == null) target = findLockedChest(player().getInventory());

        if (target == null) {
            bus().message("There is nothing locked here.");
            return false;
        }

        for (Item item : player().getInventory()) {
            if (item instanceof Key key && target.unlock(key)) {
                bus().message("The " + key.getName() + " turns. "
                        + target.getName() + " opens.");
                if (BossRoomPopulator.HOARD_LOCK.equals(key.opens())) {
                    ctx.claimVictory(target.getValue());
                }
                return true;
            }
        }

        bus().message("You have no key that fits the "
                + target.getName() + ".");
        return false;
    }

    private LockedChest findLockedChest(List<Item> items) {
        for (Item item : items) {
            if (item instanceof LockedChest chest && chest.isLocked() && matches(chest)) {
                return chest;
            }
        }
        return null;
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