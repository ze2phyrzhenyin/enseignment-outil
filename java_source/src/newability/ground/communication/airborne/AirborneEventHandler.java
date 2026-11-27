package newability.ground.communication.airborne;

import javafx.application.Platform;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import newability.ground.communication.TransportMode;

/**
 * Applies decoded Airborne/Rejeu events to the local ground models.
 *
 * Rejeu track and flight-plan events update the shared UI models. Other events
 * are still published as text so the operator can see that Rejeu is alive.
 */
class AirborneEventHandler {

    private static final int WUCAM_FLIGHT_ID = 103;

    private final SelfTraffic trafficModel;
    private final TargetBeaconModel targetBeaconModel;
    private final Consumer<String> statusPublisher;
    private final Supplier<TransportMode> displayModeSupplier;

    AirborneEventHandler(
            SelfTraffic trafficModel,
            TargetBeaconModel targetBeaconModel,
            Consumer<String> statusPublisher,
            Supplier<TransportMode> displayModeSupplier) {
        this.trafficModel = trafficModel;
        this.targetBeaconModel = targetBeaconModel;
        this.statusPublisher = statusPublisher;
        this.displayModeSupplier = displayModeSupplier;
    }

    void handle(Map<String, String> fields) {
        String type = fields.getOrDefault("type", "");
        switch (type) {
            case "TrackMovedEvent" -> handleTrackMoved(fields);
            case "ArduinoStatus" -> publish("Arduino bridge | state=" + text(fields, "state")
                    + " | port=" + text(fields, "port")
                    + " | message=" + text(fields, "message"));
            case "ArduinoAck" -> publish("Arduino ACK | type=" + text(fields, "ackType")
                    + " | flight=" + text(fields, "flight"));
            case "ArduinoFlightPlan" -> handleArduinoFlightPlan(fields);
            case "ArduinoTx" -> publish("Arduino TX | opcode=" + text(fields, "opcode")
                    + " | result=" + text(fields, "result"));
            case "ClockEvent" -> publish("Rejeu clock | time=" + text(fields, "time")
                    + " | rate=" + text(fields, "rate")
                    + " | bs=" + text(fields, "bs"));
            case "PlnEvent" -> handlePlan(fields);
            case "EndTransmissionEvent", "TrackDiedEvent", "RangeUpdateEvent", "TrajectoryUpdateEvent" ->
                    publish("Rejeu event | type=" + type);
            default -> publish("Rejeu event | type=" + type);
        }
    }

    private void handlePlan(Map<String, String> fields) {
        String list = text(fields, "list");
        if (list.isBlank()) {
            return;
        }

        if (displayModeSupplier.get() == TransportMode.IVY) {
            Platform.runLater(() -> targetBeaconModel.setFlightPlanRoute(list));
        }
        publish("Rejeu flight plan received");
    }

    private void handleArduinoFlightPlan(Map<String, String> fields) {
        String route = text(fields, "route");
        String waypoints = text(fields, "waypoints");
        if (displayModeSupplier.get() == TransportMode.ARDUINO && !route.isBlank()) {
            Platform.runLater(() -> targetBeaconModel.setFlightPlanRoute(route));
        }
        publish("Arduino flight plan | flight=" + text(fields, "flight")
                + " | waypoints=" + waypoints
                + " | route=" + route);
    }

    private void handleTrackMoved(Map<String, String> fields) {
        try {
            int flightId = Integer.parseInt(required(fields, "flightId"));
            String callSign = required(fields, "callSign");
            String layers = required(fields, "layers");
            double x = Double.parseDouble(required(fields, "x"));
            double y = Double.parseDouble(required(fields, "y"));
            double vx = Double.parseDouble(required(fields, "vx"));
            double vy = Double.parseDouble(required(fields, "vy"));
            double afl = Double.parseDouble(required(fields, "afl"));
            double rate = Double.parseDouble(required(fields, "rate"));
            double heading = Double.parseDouble(required(fields, "heading"));
            double groundSpeed = Double.parseDouble(required(fields, "groundSpeed"));
            String tendency = required(fields, "tendency");
            String time = required(fields, "time");
            String source = fields.getOrDefault("source", "IVY");
            if ("ARDUINO".equalsIgnoreCase(source) && flightId != WUCAM_FLIGHT_ID) {
                publish("Ignored Arduino traffic for flight " + flightId);
                return;
            }

            int displayedFlightId = flightId;
            String displayedCallSign = "ARDUINO".equalsIgnoreCase(source) ? "N/A" : callSign;

            if (shouldDisplaySource(source)) {
                Platform.runLater(() -> trafficModel.updateFromIvy(
                        displayedFlightId, displayedCallSign, layers,
                        x, y, vx, vy, afl, rate, heading, groundSpeed, tendency, time
                ));
            }
        } catch (IllegalArgumentException e) {
            publish("Airborne / Rejeu event parse error: " + e.getMessage());
        }
    }

    private boolean shouldDisplaySource(String source) {
        TransportMode mode = displayModeSupplier.get();
        if (mode == TransportMode.ARDUINO) {
            return "ARDUINO".equalsIgnoreCase(source);
        }
        return !"ARDUINO".equalsIgnoreCase(source);
    }

    private String required(Map<String, String> fields, String key) {
        String value = fields.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("missing " + key);
        }
        return value;
    }

    private String text(Map<String, String> fields, String key) {
        String value = fields.get(key);
        return value == null ? "" : value;
    }

    private void publish(String message) {
        statusPublisher.accept(message);
    }

}
