package dungeonforge.gui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Glyphs only, using the same square positions as the tile look. */
public final class AsciiRenderer implements TileRenderer {
    @Override public String name() { return "ascii"; }

    @Override public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile, double x, double y, double size, Palette p) {
        String glyph = tile.here() ? "@" : !tile.seen() ? "?" : switch (tile.kind()) {
            case MONSTER -> "!";
            case STAIRS -> ">";
            case LOOT -> "$";
            case EMPTY -> ".";
        };
        gc.setFill(tile.door() != null ? Color.GOLD : tile.here() ? p.accent() : Color.WHITE);
        gc.setFont(Font.font("Monospaced", Math.max(1, size * .5)));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(glyph, x + size / 2, y + size / 2);
    }
}
