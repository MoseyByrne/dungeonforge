package dungeonforge.gui;

import dungeonforge.session.GameSession;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Composition root: one session shared by the model observer and input controller. */
public final class DungeonForgeApp extends Application {
    @Override public void start(Stage stage) throws Exception {
        GameViewModel vm = new GameViewModel();
        GameSession session = GameSession.start("Adventurer", vm);
        vm.watch(session);
        List<GameController> controllers = controllersFor(getParameters().getNamed(), session);
        FXMLLoader loader = new FXMLLoader(DungeonForgeApp.class.getResource("dungeon.fxml"));
        loader.setControllerFactory(type -> new DungeonView(vm, controllers));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1120, 780);
        scene.getStylesheets().add(DungeonForgeApp.class.getResource("dungeon.css").toExternalForm());
        stage.titleProperty().bind(vm.titleProperty());
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(640);
        vm.runningProperty().addListener((obs, wasRunning, running) -> { if (!running) stage.close(); });
        stage.show();
        ((DungeonView) loader.getController()).focusMap();
    }

    static List<GameController> controllersFor(Map<String, String> named, GameSession session) throws IOException {
        GameController play = new PlayController(session);
        if (!named.containsKey("replay")) return List.of(play);
        return List.of(new ReplayController(session, ReplayController.readScript(Path.of(named.get("replay")))), play);
    }

    public static void main(String[] args) { launch(args); }
}
