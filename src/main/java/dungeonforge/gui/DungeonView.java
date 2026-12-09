package dungeonforge.gui;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;

/** FXML controller: wires the composite of widgets to the observable presentation. */
public final class DungeonView {
    private final GameViewModel vm;
    private final PlayController controller;
    private final MapPainter painter = new MapPainter();
    @FXML private BorderPane root;
    @FXML private VBox header;
    @FXML private Label titleLabel;
    @FXML private Label locationLabel;
    @FXML private Label modeLabel;
    @FXML private Label statsLabel;
    @FXML private Label gearLabel;
    @FXML private ProgressBar healthBar;
    @FXML private VBox mapColumn;
    @FXML private Pane mapHolder;
    @FXML private Canvas mapCanvas;
    @FXML private Label keyHelp;
    @FXML private VBox sidePanel;
    @FXML private ListView<String> logList;
    @FXML private TreeView<String> packTree;
    @FXML private VBox footer;
    @FXML private FlowPane actions;
    @FXML private HBox commandRow;
    @FXML private TextField commandBox;
    @FXML private Button sendButton;

    public DungeonView(GameViewModel vm, PlayController controller) {
        this.vm = vm;
        this.controller = controller;
    }

    @FXML private void initialize() {
        titleLabel.textProperty().bind(vm.titleProperty());
        locationLabel.textProperty().bind(vm.locationProperty());
        modeLabel.textProperty().bind(vm.modeProperty());
        statsLabel.textProperty().bind(vm.statsProperty());
        gearLabel.textProperty().bind(vm.gearProperty());
        healthBar.progressProperty().bind(vm.hpFractionBinding());
        logList.setItems(vm.getLog());
        logList.setCellFactory(list -> new ListCell<>() {
            private final Label line = new Label();
            {
                line.setWrapText(true);
                line.prefWidthProperty().bind(list.widthProperty().subtract(32));
            }
            @Override protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                line.setText(empty ? null : text);
                setGraphic(empty ? null : line);
            }
        });
        vm.getLog().addListener((ListChangeListener<String>) change -> logList.scrollTo(vm.getLog().size() - 1));
        mapCanvas.widthProperty().bind(mapHolder.widthProperty());
        mapCanvas.heightProperty().bind(mapHolder.heightProperty());
        mapCanvas.widthProperty().addListener(obs -> redraw());
        mapCanvas.heightProperty().addListener(obs -> redraw());
        vm.mapProperty().addListener(obs -> redraw());
        vm.packProperty().addListener(obs -> rebuildPack());
        vm.getActions().addListener((ListChangeListener<String>) change -> rebuildActions());
        root.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (commandBox.isFocused()) {
                if (event.getCode() == KeyCode.ESCAPE) {
                    mapCanvas.requestFocus();
                    event.consume();
                }
                return;
            }
            if (!event.isControlDown() && !event.isAltDown() && !event.isMetaDown()
                    && controller.keyPressed(event.getCode())) event.consume();
        });
        mapCanvas.setOnMouseClicked(event -> {
            mapCanvas.requestFocus();
            var tile = MapPainter.tileAt(vm.mapProperty().get(), mapCanvas.getWidth(),
                    mapCanvas.getHeight(), event.getX(), event.getY());
            if (tile != null && tile.door() != null) controller.submit(tile.door());
        });
        rebuildPack();
        rebuildActions();
        redraw();
    }

    @FXML private void submitCommand() {
        String line = commandBox.getText();
        commandBox.clear();
        controller.submit(line);
    }

    public void focusMap() { mapCanvas.requestFocus(); }

    private void redraw() {
        painter.paint(mapCanvas.getGraphicsContext2D(), vm.mapProperty().get(),
                mapCanvas.getWidth(), mapCanvas.getHeight());
    }

    private void rebuildActions() {
        actions.getChildren().clear();
        for (String verb : vm.getActions()) {
            Button button = new Button(verb);
            button.setOnAction(event -> { controller.submit(verb); mapCanvas.requestFocus(); });
            actions.getChildren().add(button);
        }
    }

    private void rebuildPack() {
        PackNode pack = vm.packProperty().get();
        packTree.setRoot(pack == null ? null : tree(pack));
    }

    private TreeItem<String> tree(PackNode node) {
        TreeItem<String> item = new TreeItem<>(node.label());
        for (PackNode child : node.children()) item.getChildren().add(tree(child));
        item.setExpanded(true);
        return item;
    }
}
