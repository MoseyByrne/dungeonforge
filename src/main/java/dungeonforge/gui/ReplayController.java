package dungeonforge.gui;

import dungeonforge.session.GameSession;
import javafx.scene.input.KeyCode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** Advances a recorded command stream on demand, using the live session. */
public final class ReplayController implements GameController {
    private final GameSession session;
    private final List<String> script;
    private int cursor;

    public ReplayController(GameSession session, List<String> script) {
        this.session = Objects.requireNonNull(session);
        this.script = List.copyOf(script);
    }

    public static List<String> readScript(Path path) throws IOException {
        try (var lines = Files.lines(path)) {
            return lines.map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#")).toList();
        }
    }

    public int played() { return cursor; }

    public boolean step() {
        if (cursor >= script.size() || !session.isRunning()) return false;
        session.runLine(script.get(cursor++));
        return true;
    }

    @Override public void submit(String line) { step(); }

    @Override public boolean keyPressed(KeyCode key) {
        if (key != KeyCode.SPACE && key != KeyCode.RIGHT && key != KeyCode.ENTER && key != KeyCode.N) return false;
        step();
        return true;
    }

    @Override public String name() { return "replay"; }

    @Override public String keyHelp() {
        return "Space / Right / Enter / N: next recorded command · Esc: leave command box\n"
                + "Buttons and typed commands advance replay. Select play to take control.";
    }
}
