package dungeonforge.gui;

import javafx.scene.input.KeyCode;

/** Strategy for interpreting the same window's input. */
public interface GameController {
    void submit(String line);
    boolean keyPressed(KeyCode key);
    String keyHelp();
    String name();
}
