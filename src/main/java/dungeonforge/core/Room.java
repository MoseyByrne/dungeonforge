package dungeonforge.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Iterator;
import dungeonforge.items.Chest;
import dungeonforge.items.Item;

/**
 * WEEK 1 -- one room of the dungeon.
 * WEEK 3 (US-1.2) -- flavour text is picked from the one seeded source.
 */
public class Room {

    private final String id;
    private String flavor;
    private int x;
    private int y;
    private boolean placed;
    private final List<Monster> monsters = new ArrayList<>();
    private final List<Item> floorItems = new ArrayList<>();

    /** WEEK 7 (provided): where you can walk from here. Week 10's generators make this a real graph. */
    private final Map<String, Room> exits = new LinkedHashMap<>();

    public Room(String id) {
        this.id = id;
        this.flavor = "";
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isPlaced() { return placed; }

    public void placeAt(int x, int y) {
        this.x = x;
        this.y = y;
        this.placed = true;
    }

    public String getId()               { return id; }
    public String getFlavor()           { return flavor; }
    public void setFlavor(String f)     { this.flavor = f; }
    public List<Monster> getMonsters()  { return monsters; }
    public void addMonster(Monster m)   { monsters.add(m); }
    public List<Item> getFloorItems()   { return floorItems; }
    public void addItem(Item i)         { floorItems.add(i); }

    /** Returns a fresh iterator over floor items and chest contents. */
    public Iterator<Item> contents() {
        return new CompositeIterator(floorItems.iterator());
    }

    /** Allows callers to use an enhanced for loop. */
    public Iterable<Item> asContents() {
        return this::contents;
    }

    /** Returns top-level chests stored on the floor. */
    public List<Chest> getChests() {
        List<Chest> chests = new ArrayList<>();
        for (Item item : floorItems) {
            if (item instanceof Chest chest) {
                chests.add(chest);
            }
        }
        return chests;
    }

    public Map<String, Room> getExits()      { return exits; }
    public Room getExit(String direction)    { return exits.get(direction.toLowerCase()); }
    public void link(String direction, Room to) { exits.put(direction.toLowerCase(), to); }
    /** The first monster still standing, or null. */
    public Monster firstLivingIn() {
        for (Monster m : monsters) if (m.isAlive()) return m;
        return null;
    }

    public boolean hasLivingMonsters() {
        for (Monster m : monsters) if (m.isAlive()) return true;
        return false;
    }
}
