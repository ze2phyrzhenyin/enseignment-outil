package newability.airborne.arduino;

import newability.airborne.proxy.ProxyFrame;

import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.Map;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import jssc.SerialPortException;
import jssc.SerialPortList;

public class ArduinoBridge {

    private static final String REQUEST_FLIGHT_PLAN_LINE = "CMD|0x71|REQUEST_FLIGHT_PLAN|";

    private final ArduinoProxyFrameFormatter formatter = new ArduinoProxyFrameFormatter();
    private final ArduinoCommandEncoder commandEncoder = new ArduinoCommandEncoder();
    private final ArduinoSerialLink serialLink = new ArduinoSerialLink(this::handleLine);
    private final Consumer<String> proxyPublisher;
    private final Consumer<String> statusPublisher;
    private final ConcurrentMap<String, PendingOrder> pendingOrders = new ConcurrentHashMap<>();
    private PendingOrder awaitingTx;

    public ArduinoBridge(Consumer<String> proxyPublisher, Consumer<String> statusPublisher) {
        this.proxyPublisher = proxyPublisher;
        this.statusPublisher = statusPublisher;
    }

    public void start() {
        if (!Boolean.parseBoolean(System.getProperty("airborne.arduino.enabled", "true"))) {
            publishStatus("Arduino bridge disabled.");
            proxyPublisher.accept(formatter.statusLine("state", "DISABLED"));
            return;
        }

        String portName = configuredOrFirstPort();
        if (portName == null || portName.isBlank()) {
            publishStatus("Arduino bridge not started: no serial port found.");
            proxyPublisher.accept(formatter.statusLine("state", "NO_PORT"));
            return;
        }

        try {
            serialLink.open(portName);
            publishStatus("Arduino bridge connected on " + portName + " at 9600 baud.");
            proxyPublisher.accept(formatter.statusLine("state", "CONNECTED", "port", portName, "baud", 9600));
            requestFlightPlanSnapshot();
        } catch (SerialPortException ex) {
            publishStatus("Arduino bridge connection failed: " + ex.getMessage());
            proxyPublisher.accept(formatter.statusLine("state", "ERROR", "message", ex.getMessage()));
        }
    }

    public void stop() {
        try {
            clearPendingOrders();
            serialLink.close();
            proxyPublisher.accept(formatter.statusLine("state", "DISCONNECTED"));
        } catch (SerialPortException ex) {
            publishStatus("Arduino bridge disconnect failed: " + ex.getMessage());
        }
    }

    public String sendGroundOrder(String kind, Map<String, String> fields) throws SerialPortException {
        String line = commandEncoder.encode(kind, fields);
        PendingOrder pendingOrder = new PendingOrder(kind, requiresWucamAck(line));
        synchronized (this) {
            awaitingTx = pendingOrder;
            serialLink.writeLine(line);
        }
        if (pendingOrder.requiresWucamAck()) {
            return "Arduino command awaiting WUCAM ACK | kind=" + kind;
        }
        return "Arduino command transmitted | kind=" + kind;
    }

    private String configuredOrFirstPort() {
        String configured = System.getProperty("airborne.arduino.port", "").trim();
        if (!configured.isBlank()) {
            return configured;
        }

        String[] ports = SerialPortList.getPortNames();
        return Arrays.stream(ports)
                .filter(this::isLikelyArduinoPort)
                .sorted(Comparator.comparingInt(this::portPreference))
                .findFirst()
                .orElse(ports.length == 0 ? null : ports[0]);
    }

    private boolean isLikelyArduinoPort(String portName) {
        String lower = portName == null ? "" : portName.toLowerCase();
        return lower.contains("usbmodem")
                || lower.contains("usbserial")
                || lower.contains("wchusbserial")
                || lower.contains("arduino");
    }

    private int portPreference(String portName) {
        String lower = portName == null ? "" : portName.toLowerCase();
        if (lower.startsWith("/dev/cu.")) {
            return 0;
        }
        if (lower.startsWith("cu.")) {
            return 1;
        }
        return 2;
    }

    private void handleLine(String line) {
        handleProtocolLine(line);
        String frame = formatter.format(line);
        if (!frame.isBlank()) {
            proxyPublisher.accept(frame);
        }
    }

    private void handleProtocolLine(String line) {
        if (line == null || line.isBlank()) {
            return;
        }
        if (line.startsWith("TX|")) {
            handleTx(line);
            return;
        }
        if (line.startsWith("ACK|")) {
            handleAck(line);
            return;
        }
        if (line.startsWith("ERR|")) {
            synchronized (this) {
                awaitingTx = null;
            }
        }
    }

    private void handleTx(String line) {
        String[] parts = line.split("\\|");
        Map<String, String> fields = keyValueFields(parts, 4);
        String result = part(parts, 3);
        PendingOrder pendingOrder;
        synchronized (this) {
            pendingOrder = awaitingTx;
            awaitingTx = null;
        }

        if (pendingOrder == null) {
            return;
        }

        if (!"0".equals(result)) {
            proxyPublisher.accept(ProxyFrame.line("ERR",
                    "source", "arduino_tx",
                    "message", "WUCAM radio TX failed | result=" + result,
                    "kind", pendingOrder.kind()));
            return;
        }

        if (!pendingOrder.requiresWucamAck()) {
            proxyPublisher.accept(ProxyFrame.line("ORDER_ACK",
                    "kind", pendingOrder.kind(),
                    "result", "WUCAM command transmitted"));
            return;
        }

        String crc = normalizeCrc(fields.get("crc"));
        if (crc.isBlank()) {
            proxyPublisher.accept(ProxyFrame.line("ERR",
                    "source", "arduino_tx",
                    "message", "WUCAM TX did not report a CRC.",
                    "kind", pendingOrder.kind()));
            return;
        }

        pendingOrders.put(crc, pendingOrder);
    }

    private void handleAck(String line) {
        String[] parts = line.split("\\|");
        Map<String, String> fields = keyValueFields(parts, 1);
        String crc = normalizeCrc(fields.get("crc"));
        if (crc.isBlank()) {
            return;
        }

        PendingOrder pendingOrder = pendingOrders.remove(crc);
        if (pendingOrder == null) {
            publishStatus("WUCAM ACK for unknown CRC | crc=" + crc);
            return;
        }

        String type = fields.getOrDefault("type", "");
        if ("WILCO".equalsIgnoreCase(type)) {
            proxyPublisher.accept(ProxyFrame.line("ORDER_ACK",
                    "kind", pendingOrder.kind(),
                    "result", "WUCAM WILCO | crc=" + crc));
            requestFlightPlanSnapshot();
            return;
        }

        proxyPublisher.accept(ProxyFrame.line("ERR",
                "source", "wucam_ack",
                "message", "WUCAM " + type + " | reason=" + fields.getOrDefault("reason", "")
                + " | crc=" + crc,
                "kind", pendingOrder.kind()));
    }

    public void requestFlightPlanSnapshot() {
        if (!serialLink.isOpen()) {
            return;
        }
        try {
            serialLink.writeLine(REQUEST_FLIGHT_PLAN_LINE);
        } catch (SerialPortException e) {
            publishStatus("WUCAM flight plan request failed: " + e.getMessage());
        }
    }

    private void clearPendingOrders() {
        synchronized (this) {
            awaitingTx = null;
        }
        pendingOrders.clear();
    }

    private boolean requiresWucamAck(String line) {
        return line.contains("|CLIMB_DESCEND|")
                || line.contains("|TURN_HEADING|")
                || line.contains("|DIRECT_TO|")
                || line.contains("|NEW_FLIGHT_PLAN|")
                || line.contains("|RESET_WITH_PLAN|");
    }

    private Map<String, String> keyValueFields(String[] parts, int startIndex) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = startIndex; i < parts.length; i++) {
            String token = parts[i];
            int separator = token.indexOf('=');
            if (separator > 0) {
                fields.put(token.substring(0, separator), token.substring(separator + 1));
            }
        }
        return fields;
    }

    private String part(String[] parts, int index) {
        return index < parts.length ? parts[index] : "";
    }

    private String normalizeCrc(String crc) {
        if (crc == null || crc.isBlank()) {
            return "";
        }
        String text = crc.trim().toUpperCase(java.util.Locale.ROOT);
        return text.startsWith("0X") ? text : "0X" + text;
    }

    private void publishStatus(String status) {
        if (statusPublisher != null) {
            statusPublisher.accept(status);
        }
    }

    private static final class PendingOrder {

        private final String kind;
        private final boolean requiresWucamAck;

        private PendingOrder(String kind, boolean requiresWucamAck) {
            this.kind = kind;
            this.requiresWucamAck = requiresWucamAck;
        }

        private String kind() {
            return kind;
        }

        private boolean requiresWucamAck() {
            return requiresWucamAck;
        }
    }
}
