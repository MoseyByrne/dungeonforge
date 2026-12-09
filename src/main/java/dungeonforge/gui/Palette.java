package dungeonforge.gui;

import javafx.scene.paint.Color;
import java.util.Locale;

/** Colours belong to the view, never to the dungeon model. */
public record Palette(Color background, Color room, Color corridor, Color accent) {
    public static Palette forTheme(String theme) {
        String name = theme == null ? "" : theme.toLowerCase(Locale.ROOT);
        Color accent = (name.contains("frost") || name.contains("winter")) ? Color.web("#8ed9ef")
                : name.contains("forge") ? Color.web("#f49b69") : Color.web("#9fcba0");
        return new Palette(Color.web("#111922"), Color.web("#293744"),
                Color.web("#566776"), accent);
    }
}
