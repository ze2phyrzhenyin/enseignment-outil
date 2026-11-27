package newability.ground.communication;

import newability.ground.communication.airborne.AirborneIvyTransport;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Starts and stops the Airborne/Rejeu transport used by the ground station.
 *
 * The manager is the bridge between the UI and the Ivy transport. It resets
 * the aircraft model before a new connection and publishes readable status text
 * through a JavaFX-friendly status model.
 */
public class CommunicationManager {

    private final SelfTraffic traffic;
    private final TargetBeaconModel targetBeacon;
    private final AirborneIvyTransport transport;
    private final CommunicationStatusModel statusModel = new CommunicationStatusModel();
    private final ObjectProperty<TransportMode> displayMode = new SimpleObjectProperty<>(TransportMode.IVY);
    private final List<Consumer<String>> statusObservers = new ArrayList<>();
    private UplinkOrder pendingWucamTargetOrder;

    public CommunicationManager(SelfTraffic traffic, TargetBeaconModel targetBeacon) {
        this.traffic = traffic;
        this.targetBeacon = targetBeacon;
        this.transport = new AirborneIvyTransport(traffic, targetBeacon, displayMode::get);
        this.transport.setStatusListener(this::publishStatus);
        this.displayMode.addListener((observable, oldMode, newMode) -> transport.publishDisplayMode(newMode));
    }

    public void start() {
        try {
            traffic.reset();
            targetBeacon.clear();
            statusModel.reset();
            transport.start();
        } catch (Exception e) {
            publishStatus("Airborne connection failed: " + e.getMessage());
        }
    }

    public void stop() {
        transport.stop();
    }

    public CommunicationStatusModel statusModel() {
        return statusModel;
    }

    public ObjectProperty<TransportMode> displayModeProperty() {
        return displayMode;
    }

    public void setDisplayMode(TransportMode mode) {
        displayMode.set(mode == null ? TransportMode.IVY : mode);
    }

    public String sendOrder(UplinkOrder order) {
        statusModel.setRecentOrderText(orderText(order));
        try {
            String message = transport.sendOrder(order, commandRoute());
            if (isTargetOrder(order) && commandRoute() == CommandRoute.ARDUINO) {
                pendingWucamTargetOrder = order;
            } else if ("AIRCRAFT_DIRECT".equals(order.kind())) {
                targetBeacon.setDirectTarget(order.fields().get("value"));
            } else if ("AIRCRAFT_HEADING".equals(order.kind())) {
                targetBeacon.setHeadingTarget(order.fields().get("To"));
            }
            statusModel.setCommandExecutionStatus("Waiting for airborne acknowledgement.");
            publishStatus(message);
            return message;
        } catch (Exception e) {
            pendingWucamTargetOrder = null;
            String message = "Uplink failed: " + e.getMessage();
            statusModel.setCommandExecutionStatus(message);
            publishStatus(message);
            return message;
        }
    }

    public void addStatusObserver(Consumer<String> observer) {
        if (observer != null) {
            statusObservers.add(observer);
        }
    }

    private void publishStatus(String message) {
        updatePendingWucamTarget(message);
        statusModel.publish(message);
        statusObservers.forEach(observer -> observer.accept(message));
    }

    private void updatePendingWucamTarget(String message) {
        if (pendingWucamTargetOrder == null) {
            return;
        }

        String safeMessage = message == null ? "" : message;
        String lower = safeMessage.toLowerCase();
        if (lower.contains("unable")
                || lower.contains("failed")
                || lower.contains("error")
                || lower.contains("timeout")) {
            pendingWucamTargetOrder = null;
            return;
        }

        if (safeMessage.startsWith("Command sent") && lower.contains("wucam wilco")) {
            UplinkOrder confirmedOrder = pendingWucamTargetOrder;
            pendingWucamTargetOrder = null;
            runOnFxThread(() -> applyTargetOrder(confirmedOrder));
        }
    }

    private boolean isTargetOrder(UplinkOrder order) {
        return "AIRCRAFT_DIRECT".equals(order.kind()) || "AIRCRAFT_HEADING".equals(order.kind());
    }

    private void applyTargetOrder(UplinkOrder order) {
        if ("AIRCRAFT_DIRECT".equals(order.kind())) {
            targetBeacon.setDirectTarget(order.fields().get("value"));
        } else if ("AIRCRAFT_HEADING".equals(order.kind())) {
            targetBeacon.setHeadingTarget(order.fields().get("To"));
        }
    }

    private String orderText(UplinkOrder order) {
        StringBuilder text = new StringBuilder(order.kind())
                .append(" | route=")
                .append(commandRoute());
        order.fields().forEach((key, value) -> {
            if (value != null && !value.isBlank()) {
                text.append(" | ").append(key).append('=').append(value);
            }
        });
        return text.toString();
    }

    private CommandRoute commandRoute() {
        return displayMode.get() == TransportMode.ARDUINO ? CommandRoute.ARDUINO : CommandRoute.IVY;
    }

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }
}
