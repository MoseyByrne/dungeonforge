package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.scene.input.KeyCode;
import java.util.Map;
import java.util.Objects;

/** Translates input into the same words the console uses. */
public final class PlayController {
    private static final Map<KeyCode, String> KEYS = Map.ofEntries(
            Map.entry(KeyCode.UP, "north"), Map.entry(KeyCode.W, "north"),
            Map.entry(KeyCode.DOWN, "south"), Map.entry(KeyCode.S, "south"),
            Map.entry(KeyCode.LEFT, "west"), Map.entry(KeyCode.A, "west"),
            Map.entry(KeyCode.RIGHT, "east"), Map.entry(KeyCode.D, "east"),
            Map.entry(KeyCode.PAGE_DOWN, "down"), Map.entry(KeyCode.X, "down"),
            Map.entry(KeyCode.SPACE, "attack"), Map.entry(KeyCode.L, "look"),
            Map.entry(KeyCode.T, "take"), Map.entry(KeyCode.U, "undo"),
            Map.entry(KeyCode.Q, "quests"));
    private final GameSession session;

    public PlayController(GameSession session) { this.session = Objects.requireNonNull(session); }

    public void submit(String line) {
        if (line != null && !line.isBlank() && session.isRunning()) session.runLine(line.trim());
    }

    public boolean keyPressed(KeyCode key) {
        String word = key == null ? null : KEYS.get(key);
        if (word == null) return false;
        submit(word);
        return true;
    }
}
