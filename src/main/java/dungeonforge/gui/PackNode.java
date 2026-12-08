package dungeonforge.gui;

import dungeonforge.core.Player;
import dungeonforge.items.Item;

import java.util.ArrayList;
import java.util.List;

/** The inventory Composite copied into immutable values for a tree view. */
public record PackNode(String label, List<PackNode> children) {
    public PackNode {
        children = List.copyOf(children);
    }

    public boolean isLeaf() { return children.isEmpty(); }

    public static PackNode of(Player player) {
        List<PackNode> children = new ArrayList<>();
        for (Item item : player.getInventory()) {
            children.add(nodeFor(item, player));
        }
        return new PackNode("Pack", children);
    }

    private static PackNode nodeFor(Item item, Player player) {
        String mark = item == player.getEquippedWeapon() ? " (wielded)"
                : item == player.getWornArmor() ? " (worn)" : "";
        List<PackNode> children = new ArrayList<>();
        item.children().forEachRemaining(child -> children.add(nodeFor(child, player)));
        return new PackNode(item.describe() + mark, children);
    }
}
