package dungeonforge.gui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Renders snapshots; geometry is shared by painting and hit testing. */
public final class MapPainter {
    public record Frame(double left, double top, double size) { }

    public static Frame frameFor(MapSnapshot map, double width, double height) {
        double size = Math.max(0, Math.min((width - 32) / Math.max(1, map.width()),
                (height - 32) / Math.max(1, map.height())));
        return new Frame((width - map.width() * size) / 2,
                (height - map.height() * size) / 2, size);
    }

    public static MapSnapshot.Tile tileAt(MapSnapshot map, double width, double height, double x, double y) {
        if (map == null) return null;
        Frame f = frameFor(map, width, height);
        if (f.size() <= 0 || x < f.left() || y < f.top()) return null;
        int col = (int) Math.floor((x - f.left()) / f.size());
        int row = (int) Math.floor((y - f.top()) / f.size());
        if (col >= map.width() || row >= map.height()) return null;
        return map.at(col, row);
    }

    public void paint(GraphicsContext gc, MapSnapshot map, double width, double height) {
        Palette p = Palette.forTheme(map == null ? "" : map.theme());
        gc.setFill(p.background());
        gc.fillRect(0, 0, width, height);
        if (map == null) return;
        Frame f = frameFor(map, width, height);
        if (f.size() <= 0) return;
        gc.setStroke(p.corridor());
        gc.setLineWidth(Math.max(1, f.size() * .06));
        for (var link : map.links()) {
            gc.strokeLine(f.left() + (link.x1() + .5) * f.size(), f.top() + (link.y1() + .5) * f.size(),
                    f.left() + (link.x2() + .5) * f.size(), f.top() + (link.y2() + .5) * f.size());
        }
        for (var tile : map.tiles()) drawTile(gc, tile, f.left() + tile.x() * f.size(),
                f.top() + tile.y() * f.size(), f.size(), p);
    }

    private void drawTile(GraphicsContext gc, MapSnapshot.Tile tile, double x, double y, double size, Palette p) {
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
