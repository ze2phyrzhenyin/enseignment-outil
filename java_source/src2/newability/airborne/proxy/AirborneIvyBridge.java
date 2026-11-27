package newability.airborne.proxy;

import fr.dgac.ivy.Ivy;
import fr.dgac.ivy.IvyClient;
import fr.dgac.ivy.IvyException;
import fr.dgac.ivy.IvyMessageListener;
import newability.airborne.arduino.ArduinoBridge;
import newability.airborne.rejeu.RejeuService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * IvyBus bridge between the ground station and airborne service.
 *
 * ORDER/EVENT payloads stay the same as the ground UI frames.
 */
public class AirborneIvyBridge {

    private static final String DEFAULT_DOMAIN = "224.255.255.255:2010";
    private static final String AIR_TO_GROUND_PREFIX = "AirToGround";
    private static final String GROUND_TO_AIR_PATTERN = "^GroundToAir (.*)$";

    private final RejeuService service;
    private final String ivyDomain;
    private final String appName;
    private final Consumer<String> statusPublisher;
    private ArduinoBridge arduinoBridge;

    private volatile String activeMode = "IVY";
    private Ivy bus;

    public AirborneIvyBridge(RejeuService service, Consumer<String> statusPublisher) {
        this.service = service;
        this.statusPublisher = statusPublisher == null ? message -> {
        } : statusPublisher;
        this.ivyDomain = System.getProperty("airborne.bridge.ivy.domain",
                System.getProperty("airborne.ivy.domain", DEFAULT_DOMAIN));
        this.appName = System.getProperty("airborne.bridge.app.name", "AirborneIvyBridge");
    }

    public void setArduinoBridge(ArduinoBridge arduinoBridge) {
        this.arduinoBridge = arduinoBridge;
    }

    public void start() throws IvyException {
        stop();
        bus = new Ivy(appName, appName + " Ready", null);
        bus.bindMsg(GROUND_TO_AIR_PATTERN, new IvyMessageListener() {
            @Override
            public void receive(IvyClient client, String[] args) {
                if (args.length > 0) {
                    handleGroundLine(args[0].trim());
                }
            }
        });
        bus.start(ivyDomain);
        publishStatus("Airborne Ivy bridge connected | domain=" + ivyDomain);
    }

    public void stop() {
        if (bus != null) {
            bus.stop();
            bus = null;
        }
    }

    public void broadcast(String line) {
        if (!shouldBroadcast(line)) {
            return;
        }
        try {
            sendFrame(line);
        } catch (IvyException e) {
            publishStatus("Airborne Ivy bridge send failed: " + e.getMessage());
        }
    }

    private void handleGroundLine(String line) {
        if (line.isBlank()) {
            return;
        }

        try {
            ProxyFrame frame = ProxyFrame.parse(line);
            switch (frame.name()) {
                case "HELLO" -> handleHello();
                case "MODE" -> handleMode(frame);
                case "ORDER" -> handleOrder(frame);
                default -> throw new IllegalArgumentException("Unsupported Ivy bridge frame: " + frame.name());
            }
        } catch (Exception e) {
            broadcast(ProxyFrame.line("ERR", "source", "airborne_ivy", "message", sanitize(e.getMessage())));
        }
    }

    private void handleHello() {
        broadcast(ProxyFrame.line("LINK", "state", "CONNECTED", "port", "ivy"));
        syncActiveMode();
    }

    private void handleMode(ProxyFrame frame) {
        activeMode = normalizeRoute(frame.fields().getOrDefault("value", "IVY"));
        syncActiveMode();
    }

    private void handleOrder(ProxyFrame frame) {
        try {
            String kind = frame.fields().get("kind");
            if (kind == null || kind.isBlank()) {
                throw new IllegalArgumentException("ORDER frame is missing kind.");
            }
            String route = frame.fields().getOrDefault("route", "IVY");

            Map<String, String> orderFields = new LinkedHashMap<>(frame.fields());
            orderFields.remove("kind");
            orderFields.remove("route");
            String result = sendOrder(route, kind, orderFields);
            if ("IVY".equals(normalizeRoute(route))) {
                broadcast(ProxyFrame.line("ORDER_ACK", "kind", kind, "result", result));
            } else {
                broadcast(ProxyFrame.line("REPLY", "source", "arduino_order", "message", result));
            }
        } catch (Exception e) {
            broadcast(ProxyFrame.line("ERR", "source", "airborne_order", "message", sanitize(e.getMessage())));
        }
    }

    private String sendOrder(String route, String kind, Map<String, String> fields) throws Exception {
        return switch (normalizeRoute(route)) {
            case "IVY" -> "IVY: " + service.sendGroundOrder(kind, fields);
            case "ARDUINO" -> "ARDUINO: " + sendArduinoOrder(kind, fields);
            default -> throw new IllegalArgumentException("Unsupported command route: " + route);
        };
    }

    private String sendArduinoOrder(String kind, Map<String, String> fields) throws Exception {
        if (arduinoBridge == null) {
            throw new IllegalStateException("Arduino bridge is not configured.");
        }
        return arduinoBridge.sendGroundOrder(kind, fields);
    }

    private void requestFlightPlanSnapshot() {
        try {
            service.requestFlightPlanSnapshot();
        } catch (Exception e) {
            broadcast(ProxyFrame.line("ERR", "source", "flight_plan_sync", "message", sanitize(e.getMessage())));
        }
    }

    private void requestArduinoFlightPlanSnapshot() {
        if (arduinoBridge == null) {
            return;
        }
        arduinoBridge.requestFlightPlanSnapshot();
    }

    private boolean shouldBroadcast(String line) {
        if (line == null || line.isBlank()) {
            return false;
        }
        if (line.startsWith("LINK")
                || line.startsWith("ORDER_ACK")
                || line.startsWith("REPLY")
                || line.startsWith("ERR")) {
            return true;
        }
        if (!line.startsWith("EVENT")) {
            return true;
        }

        boolean arduinoEvent = line.contains("source=ARDUINO");
        return "ARDUINO".equals(activeMode) ? arduinoEvent : !arduinoEvent;
    }

    private void syncActiveMode() {
        if ("ARDUINO".equals(activeMode)) {
            requestArduinoFlightPlanSnapshot();
        } else {
            requestFlightPlanSnapshot();
        }
    }

    private synchronized void sendFrame(String frame) throws IvyException {
        if (bus == null) {
            throw new IvyException("Airborne Ivy bridge is not connected.");
        }
        bus.sendMsg(AIR_TO_GROUND_PREFIX + " " + frame);
    }

    private String normalizeRoute(String route) {
        if (route == null || route.isBlank()) {
            return "IVY";
        }
        return route.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return "unknown";
        }
        return value.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private void publishStatus(String status) {
        statusPublisher.accept(status);
    }
}
