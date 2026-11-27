package newability.airborne.arduino;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import newability.airborne.proxy.ProxyFrame;

class ArduinoProxyFrameFormatter {

    private static final String WUCAM_FLIGHT_ID = "103";

    private final Waypoints_BT waypoints = new Waypoints_BT();

    String format(String line) {
        if (line == null || line.isBlank()) {
            return "";
        }

        String trimmed = line.trim();
        String[] parts = trimmed.split("\\|");
        String kind = parts.length == 0 ? "" : parts[0];
        Map<String, String> fields = fieldsFrom(parts);
        if (isFlightScoped(kind) && !isTargetFlight(fields)) {
            return "";
        }

        return switch (kind) {
            case "AAR" -> aarTrackMovedLine(fields, trimmed);
            case "ACK" -> ProxyFrame.line("EVENT",
                    "type", "ArduinoAck",
                    "source", "ARDUINO",
                    "ackType", fields.get("type"),
                    "flight", WUCAM_FLIGHT_ID,
                    "reason", fields.get("reason"),
                    "code", fields.get("code"),
                    "crc", fields.get("crc"));
            case "FLIGHT_PLAN" -> ProxyFrame.line("EVENT",
                    "type", "ArduinoFlightPlan",
                    "source", "ARDUINO",
                    "flight", WUCAM_FLIGHT_ID,
                    "waypoints", fields.get("waypoints"),
                    "route", waypointIdsToRoute(fields.get("waypoints")),
                    "crc", fields.get("crc"));
            case "TX" -> ProxyFrame.line("EVENT",
                    "type", "ArduinoTx",
                    "source", "ARDUINO",
                    "opcode", part(parts, 1),
                    "value", part(parts, 2),
                    "result", part(parts, 3),
                    "crc", fields.get("crc"));
            case "ERR" -> ProxyFrame.line("ERR",
                    "source", "arduino",
                    "message", errorMessage(parts, fields));
            default -> "";
        };
    }

    private boolean isFlightScoped(String kind) {
        return "AAR".equals(kind) || "ACK".equals(kind) || "FLIGHT_PLAN".equals(kind);
    }

    private boolean isTargetFlight(Map<String, String> fields) {
        String flight = fields.get("flight");
        return WUCAM_FLIGHT_ID.equals(flight == null ? "" : flight.trim());
    }

    String statusLine(Object... keyAndValuePairs) {
        Object[] fields = new Object[keyAndValuePairs.length + 4];
        fields[0] = "type";
        fields[1] = "ArduinoStatus";
        fields[2] = "source";
        fields[3] = "ARDUINO";
        System.arraycopy(keyAndValuePairs, 0, fields, 4, keyAndValuePairs.length);
        return ProxyFrame.line("EVENT", fields);
    }

    private String aarTrackMovedLine(Map<String, String> fields, String rawLine) {
        try {
            double heading = parseDouble(required(fields, "heading"));
            return ProxyFrame.line("EVENT",
                    "type", "TrackMovedEvent",
                    "source", "ARDUINO",
                    "flightId", WUCAM_FLIGHT_ID,
                    "callSign", "N/A",
                    "ssr", "N/A",
                    "layers", "N/A",
                    "x", scaledNumber(required(fields, "x"), 100.0),
                    "y", scaledNumber(required(fields, "y"), 100.0),
                    "vx", scaledNumber(required(fields, "vx"), 10.0),
                    "vy", scaledNumber(required(fields, "vy"), 10.0),
                    "afl", required(fields, "afl"),
                    "rate", "0",
                    "heading", heading < 0.0 ? "NaN" : formatNumber(heading),
                    "groundSpeed", required(fields, "gs"),
                    "tendency", "N/A",
                    "time", required(fields, "time"));
        } catch (IllegalArgumentException ex) {
            return ProxyFrame.line("ERR",
                    "source", "arduino_aar",
                    "message", ex.getMessage(),
                    "raw", rawLine);
        }
    }

    private Map<String, String> fieldsFrom(String[] parts) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            int equals = part.indexOf('=');
            if (equals <= 0) {
                continue;
            }
            fields.put(part.substring(0, equals).trim(), part.substring(equals + 1).trim());
        }
        return fields;
    }

    private String errorMessage(String[] parts, Map<String, String> fields) {
        if (!fields.isEmpty()) {
            StringBuilder text = new StringBuilder();
            fields.forEach((key, value) -> {
                if (text.length() > 0) {
                    text.append(" | ");
                }
                text.append(key).append('=').append(value);
            });
            return text.toString();
        }
        return String.join("|", parts);
    }

    private String part(String[] parts, int index) {
        return index < parts.length ? parts[index] : "";
    }

    private String waypointIdsToRoute(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        StringBuilder route = new StringBuilder();
        for (String token : text.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isBlank()) {
                continue;
            }
            String name = waypointName(trimmed);
            if (route.length() > 0) {
                route.append(' ');
            }
            route.append(name);
        }
        return route.toString();
    }

    private String waypointName(String waypointId) {
        try {
            int index = Integer.parseInt(waypointId);
            String name = waypoints.getName(index);
            return "no_name".equals(name) ? waypointId : name;
        } catch (NumberFormatException e) {
            return waypointId;
        }
    }

    private String required(Map<String, String> fields, String key) {
        String value = fields.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("missing " + key);
        }
        return value;
    }

    private String scaledNumber(String text, double divisor) {
        return formatNumber(parseDouble(text) / divisor);
    }

    private double parseDouble(String text) {
        return Double.parseDouble(text.trim());
    }

    private String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "NaN";
        }
        if (Math.rint(value) == value) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
