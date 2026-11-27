package newability.ground.ui.panel;

import fr.enac.sita.visuradar.model.Airspace;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import newability.ground.communication.CommunicationManager;
import newability.ground.communication.TransportMode;
import newability.ground.communication.UplinkOrder;
import newability.ground.guidance.GuidanceEvents;
import newability.ground.guidance.GuidanceOrderView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Container for the reusable guidance order widgets.
 */
public class OrderPanelsView extends HBox {

    private final List<GuidanceOrderView> orderViews;
    private final GuidanceOrderView headingOrderView;
    private final GuidanceOrderView speedOrderView;
    private final List<Node> wucamOnlyNodes = new ArrayList<>();
    private final OrderInputRules inputRules;

    public OrderPanelsView(CommunicationManager communicationManager, Airspace airspace) {
        super(10);
        this.inputRules = new OrderInputRules(airspace);
        setPadding(new Insets(0));
        setAlignment(Pos.TOP_LEFT);
        setMaxWidth(Double.MAX_VALUE);

        headingOrderView = new GuidanceOrderView(
                "HEADING",
                "AIRCRAFT_HEADING",
                "To",
                "Target",
                "Heading in degrees (0-359)",
                "0-359",
                inputRules::validateHeading,
                Function.identity(),
                value -> value + " deg",
                communicationManager::sendOrder);
        speedOrderView = new GuidanceOrderView(
                "SPEED",
                "AIRCRAFT_SPEED",
                "value",
                "Target",
                "Speed in kt (100-600)",
                "100-600",
                inputRules::validateSpeed,
                Function.identity(),
                value -> value + " kt",
                communicationManager::sendOrder);
        orderViews = List.of(
                new GuidanceOrderView(
                        "DIRECT TO",
                        "AIRCRAFT_DIRECT",
                        "value",
                        "Beacon",
                        "Beacon name (e.g. TOU)",
                        "TOU",
                        inputRules::validateBeacon,
                        inputRules::normalizedBeacon,
                        inputRules::normalizedBeacon,
                        communicationManager::sendOrder),
                headingOrderView,
                speedOrderView,
                new GuidanceOrderView(
                        "FLIGHT LEVEL",
                        "AIRCRAFT_LEVEL",
                        "value",
                        "Target",
                        "Flight level (0-600)",
                        "0-600",
                        inputRules::validateFlightLevel,
                        inputRules::normalizedFlightLevel,
                        value -> "FL " + inputRules.normalizedFlightLevel(value),
                        communicationManager::sendOrder)
        );
        VBox wucamButtons = wucamButtons(communicationManager);
        wucamOnlyNodes.add(wucamButtons);

        getChildren().addAll(orderViews);
        getChildren().add(wucamButtons);
        for (GuidanceOrderView orderView : orderViews) {
            HBox.setHgrow(orderView, Priority.ALWAYS);
        }
        HBox.setHgrow(wucamButtons, Priority.ALWAYS);
        communicationManager.addStatusObserver(this::handleCommunicationStatus);
        communicationManager.displayModeProperty().addListener(
                (observable, oldMode, newMode) -> updateSystemSpecificPanels(newMode));
        updateSystemSpecificPanels(communicationManager.displayModeProperty().get());
    }

    public void previewHeadingFromNd(int heading) {
        headingOrderView.guidanceOrder().handleEvent(new GuidanceEvents.InputOrder(inputRules.headingDraft(heading)));
    }

    public void confirmHeadingFromNd(int heading) {
        headingOrderView.guidanceOrder().handleEvent(new GuidanceEvents.InputOrder(inputRules.headingDraft(heading)));
        headingOrderView.guidanceOrder().handleEvent(new GuidanceEvents.ClickEnter());
    }

    private void handleCommunicationStatus(String message) {
        Platform.runLater(() -> orderViews.forEach(
                view -> view.guidanceOrder().handleCommunicationStatus(message)));
    }

    private VBox wucamButtons(CommunicationManager communicationManager) {
        Button pause = commandButton("Pause", "WUCAM_PAUSE", communicationManager);
        Button resume = commandButton("Resume", "WUCAM_RESUME", communicationManager);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox box = new VBox(8,
                panelTitle("WUCAM"),
                constraintLabel("Radio bridge commands"),
                spacer,
                pause,
                resume);
        box.setPadding(new Insets(10));
        box.setMinWidth(130);
        box.setPrefWidth(210);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMinHeight(140);
        box.getStyleClass().add("guidance-order");
        return box;
    }

    private Button commandButton(String label, String kind, CommunicationManager communicationManager) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("wucam-command-button");
        button.setOnAction(event -> communicationManager.sendOrder(new UplinkOrder(kind, Map.of())));
        return button;
    }

    private Label panelTitle(String text) {
        Label label = new Label(text);
        label.setMinHeight(Region.USE_PREF_SIZE);
        label.getStyleClass().add("guidance-title");
        return label;
    }

    private Label constraintLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.getStyleClass().add("guidance-constraint");
        return label;
    }

    private void updateSystemSpecificPanels(TransportMode mode) {
        boolean ivyOnly = mode == null || mode == TransportMode.IVY;
        speedOrderView.setVisible(ivyOnly);
        speedOrderView.setManaged(ivyOnly);
        boolean usesWucam = mode == TransportMode.ARDUINO;
        wucamOnlyNodes.forEach(node -> {
            node.setVisible(usesWucam);
            node.setManaged(usesWucam);
        });
    }
}
