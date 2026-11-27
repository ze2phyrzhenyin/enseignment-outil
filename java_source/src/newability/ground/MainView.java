package newability.ground;

import fr.enac.sita.visuradar.data.cartoxanthane.CartographyManagerXanthane;
import fr.enac.sita.visuradar.model.Airspace;
import fr.enac.sita.visuradar.model.IBaseMap;
import fr.enac.sita.visuradar.model.ICartographyManager;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import newability.ground.communication.CommunicationManager;
import newability.ground.communication.TransportMode;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;
import newability.ground.ui.nd.RadarView;
import newability.ground.ui.panel.FlightParametersView;
import newability.ground.ui.panel.OrderPanelsView;

/**
 * JavaFX entry point for the ground station.
 *
 * The startup code wires together the cartography loader, shared aircraft model,
 * Airborne/Rejeu communication, parameter panel, order panel, and navigation
 * display.
 */
public class MainView extends Application {

    private static final double DEFAULT_WINDOW_WIDTH = 1440.0;
    private static final double DEFAULT_WINDOW_HEIGHT = 900.0;
    private static final double DEFAULT_DISPLAY_AREA_HEIGHT = 560.0;

    private CommunicationManager communicationManager;

    @Override
    public void start(Stage primaryStage) {
        ICartographyManager manager = new CartographyManagerXanthane();
        Airspace airspace = new Airspace(manager);
        IBaseMap baseMap = manager.loadBaseMap();
        SelfTraffic traffic = new SelfTraffic();
        TargetBeaconModel targetBeacon = new TargetBeaconModel();
        communicationManager = new CommunicationManager(traffic, targetBeacon);

        VBox root = new VBox(12);
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(16));
        root.setFillWidth(true);

        VBox transportBox = createTransportBox(communicationManager);
        FlightParametersView panel = new FlightParametersView(
                traffic,
                targetBeacon,
                airspace,
                communicationManager.statusModel());
        OrderPanelsView orderPanels = new OrderPanelsView(communicationManager, airspace);
        RadarView radarView = new RadarView(
                baseMap,
                airspace,
                traffic,
                targetBeacon,
                orderPanels::previewHeadingFromNd,
                orderPanels::confirmHeadingFromNd);
        StackPane ndContainer = createNdContainer(radarView);

        VBox leftColumn = new VBox(12, transportBox, panel);
        leftColumn.setFillWidth(true);
        leftColumn.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(panel, Priority.ALWAYS);

        HBox upperArea = new HBox(12, leftColumn, ndContainer);
        upperArea.setFillHeight(true);
        upperArea.setMinHeight(360);
        upperArea.setPrefHeight(DEFAULT_DISPLAY_AREA_HEIGHT);
        upperArea.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(leftColumn, Priority.NEVER);
        HBox.setHgrow(ndContainer, Priority.ALWAYS);
        VBox.setVgrow(upperArea, Priority.ALWAYS);

        root.getChildren().addAll(upperArea, orderPanels);

        Scene scene = new Scene(root, DEFAULT_WINDOW_WIDTH, DEFAULT_WINDOW_HEIGHT);
        scene.getStylesheets().add(MainView.class.getResource("ground-system.css").toExternalForm());

        primaryStage.setTitle("Ground System V6.9");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(event -> communicationManager.stop());
        primaryStage.show();

        communicationManager.start();
    }

    private VBox createTransportBox(CommunicationManager comms) {
        ComboBox<TransportMode> transportSelector = new ComboBox<>();
        transportSelector.getItems().addAll(TransportMode.IVY, TransportMode.ARDUINO);
        transportSelector.valueProperty().bindBidirectional(comms.displayModeProperty());
        transportSelector.setPrefWidth(220);

        Label transportLabel = new Label("Data source");
        transportLabel.getStyleClass().add("transport-label");

        VBox box = new VBox(4, transportLabel, transportSelector);
        box.getStyleClass().add("transport-box");
        box.setPadding(new Insets(10));
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private StackPane createNdContainer(RadarView radarView) {
        StackPane ndContainer = new StackPane(radarView);
        ndContainer.setPadding(new Insets(8));
        ndContainer.setMinSize(320, 320);
        ndContainer.setPrefHeight(DEFAULT_DISPLAY_AREA_HEIGHT);
        ndContainer.setMaxHeight(Double.MAX_VALUE);
        ndContainer.setMaxWidth(Double.MAX_VALUE);
        ndContainer.getStyleClass().add("nd-container");
        radarView.prefWidthProperty().bind(ndContainer.widthProperty().subtract(16));
        radarView.prefHeightProperty().bind(ndContainer.heightProperty().subtract(16));
        return ndContainer;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
