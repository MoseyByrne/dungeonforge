package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;

/** Strategy for drawing a room within the painter's geometry. */
public interface TileRenderer {
    void drawTile(GraphicsContext gc, MapSnapshot.Tile tile, double x, double y, double size, Palette palette);
    String name();
    default boolean reveals(MapSnapshot.Tile tile) { return true; }
}
