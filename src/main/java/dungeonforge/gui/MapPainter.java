package dungeonforge.gui;

import javafx.scene.canvas.GraphicsContext;

/** Renders snapshots; geometry is shared by painting and hit testing. */
public final class MapPainter {
    private TileRenderer renderer = new TilesRenderer();

    public void setRenderer(TileRenderer renderer) {
        this.renderer = java.util.Objects.requireNonNull(renderer);
    }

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
            var from = map.at(link.x1(), link.y1());
            var to = map.at(link.x2(), link.y2());
            if (from == null || to == null || !renderer.reveals(from) || !renderer.reveals(to)) continue;
            gc.strokeLine(f.left() + (link.x1() + .5) * f.size(), f.top() + (link.y1() + .5) * f.size(),
                    f.left() + (link.x2() + .5) * f.size(), f.top() + (link.y2() + .5) * f.size());
        }
        for (var tile : map.tiles()) {
            if (renderer.reveals(tile)) renderer.drawTile(gc, tile, f.left() + tile.x() * f.size(),
                    f.top() + tile.y() * f.size(), f.size(), p);
        }
    }
}
