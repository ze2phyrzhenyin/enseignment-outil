package newability.airborne.arduino;

import java.util.Map;

/**
 * Converts ground order names to the text protocol understood by WUCAM_Bridge.
 */
class ArduinoCommandEncoder {

    private final Waypoints_BT waypoints = new Waypoints_BT();

    String encode(String kind, Map<String, String> fields) {
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("Arduino order kind is required.");
        }
        Map<String, String> safeFields = fields == null ? Map.of() : fields;
        return switch (kind) {
            case "AIRCRAFT_LEVEL" -> command("0x14", "CLIMB_DESCEND", firstValue(safeFields, "value"));
            case "AIRCRAFT_HEADING" -> command("0x5E", "TURN_HEADING", field(safeFields, "To"));
            case "AIRCRAFT_DIRECT" -> command("0x4A", "DIRECT_TO", waypointToIndex(firstValue(safeFields, "value")));
            case "WUCAM_PAUSE", "PAUSE" -> command("0x81", "PAUSE", "");
            case "WUCAM_RESUME", "RESUME" -> command("0x82", "RESUME", "");
            case "AIRCRAFT_SPEED" ->
                    throw new IllegalArgumentException("WUCAM does not support speed orders.");
            default -> throw new IllegalArgumentException("Unsupported Arduino order kind: " + kind);
        };
    }

    private String command(String opcode, String command, String value) {
        String safeValue = value == null ? "" : value.trim();
        if (requiresValue(command) && safeValue.isBlank()) {
            throw new IllegalArgumentException(command + " requires a value.");
        }
        return "CMD|" + opcode + "|" + command + "|" + safeValue;
    }

    private boolean requiresValue(String command) {
        return !("PAUSE".equals(command) || "RESUME".equals(command));
    }

    private String waypointToIndex(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Waypoint is required.");
        }
        String trimmed = value.trim();
        if (trimmed.matches("[0-9]+")) {
            return trimmed;
        }
        int index = waypoints.getIndex(trimmed);
        if (index < 0) {
            throw new IllegalArgumentException("Unknown WUCAM waypoint: " + trimmed);
        }
        return Integer.toString(index);
    }

    private String firstValue(Map<String, String> fields, String fallbackKey) {
        String value = field(fields, fallbackKey);
        if (!value.isBlank()) {
            return value;
        }
        return fields.values().stream()
                .filter(candidate -> candidate != null && !candidate.isBlank())
                .findFirst()
                .orElse("");
    }

    private String field(Map<String, String> fields, String key) {
        return fields.getOrDefault(key, "");
    }
}
