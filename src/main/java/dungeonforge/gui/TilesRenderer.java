package dungeonforge.gui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** The original room rendering, moved intact from the painter. */
public final class TilesRenderer implements TileRenderer {
    @Override public String name() { return "tiles"; }

    @Override public void drawTile(GraphicsContext gc, MapSnapshot.Tile tile, double x, double y, double size, Palette p) {
        double inset = size * .13, side = size - 2 * inset;
        gc.setFill(tile.here() ? p.accent().darker() : p.room());
        gc.fillRoundRect(x + inset, y + inset, side, side, size * .12, size * .12);
        gc.setStroke(tile.door() != null ? Color.GOLD : tile.here() ? p.accent() : p.corridor());
        gc.setLineWidth(tile.door() != null ? 3 : 1);
        gc.strokeRoundRect(x + inset, y + inset, side, side, size * .12, size * .12);
        String glyph = tile.here() ? "@" : !tile.seen() ? "?" : switch (tile.kind()) {
            case MONSTER -> "!";
            case STAIRS -> ">";
            case LOOT -> "$";
            case EMPTY -> ".";
        };
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", Math.max(1, size * .42)));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(glyph, x + size / 2, y + size / 2);
        if (tile.kind() == MapSnapshot.Kind.MONSTER && (tile.here() || tile.seen())) {
            gc.setFill(Color.web("#542d39"));
            gc.fillRect(x + inset, y + size * .83, side, size * .06);
            gc.setFill(Color.web("#ee7788"));
            gc.fillRect(x + inset, y + size * .83, side * Math.clamp(tile.monsterHealth(), 0, 1), size * .06);
        }
    }
}
