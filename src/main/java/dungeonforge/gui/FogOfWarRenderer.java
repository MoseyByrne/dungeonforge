package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;
import java.util.Objects;

/** Decorates any tile strategy with a visibility rule. */
public final class FogOfWarRenderer implements TileRenderer {
    private final TileRenderer inner;

    public FogOfWarRenderer(TileRenderer inner) { this.inner = Objects.requireNonNull(inner); }

    @Override public String name() { return "fog(" + inner.name() + ")"; }

    @Override public boolean reveals(MapSnapshot.Tile tile) {
        return (tile.here() || tile.seen() || tile.door() != null) && inner.reveals(tile);
    }

    @Override public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile, double x, double y, double size, Palette p) {
        if (reveals(tile)) inner.drawTile(gc, tile, x, y, size, p);
    }
}
