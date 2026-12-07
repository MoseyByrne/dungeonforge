package dungeonforge.generate;

import dungeonforge.core.DungeonLevel;
import dungeonforge.core.Room;

import java.util.List;

public class RingGenerator extends LevelGenerator {

    @Override
    protected void connectRooms(DungeonLevel level) {
        List<Room> rooms = level.getRooms();
        int count = rooms.size();
        if (count < 2) return;

        // Fewer than four rooms cannot form a rectangular grid loop.
        if (count < 4) {
            for (int r = 1; r < count; r++) {
                connect(rooms.get(r - 1), "north", rooms.get(r));
            }
            return;
        }

        int loop = count % 2 == 0 ? count : count - 1;
        int tall = (loop / 2 + 3) / 2;
        int wide = loop / 2 + 2 - tall;
        String[] directions = {"north", "east", "south", "west"};
        int[] lengths = {tall - 1, wide - 1, tall - 1, wide - 1};
        int at = 0;
        for (int side = 0; side < directions.length; side++) {
            for (int step = 0; step < lengths[side]; step++) {
                int next = (at + 1) % loop;
                connect(rooms.get(at), directions[side], rooms.get(next));
                at = next;
            }
        }
        if (loop < count) connect(rooms.get(0), "west", rooms.get(count - 1));
    }

    @Override
    public String shapeName() {
        return "ring";
    }
}