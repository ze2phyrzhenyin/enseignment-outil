package newability.ground.communication;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small immutable value used when a command must be written to the proxy.
 *
 * The order panels package user input into this transport-neutral command.
 */
public record UplinkOrder(String kind, Map<String, String> fields) {

    public UplinkOrder {
        fields = fields == null ? Map.of() : Map.copyOf(new LinkedHashMap<>(fields));
    }

    public UplinkOrder(String kind, String value) {
        this(kind, Map.of("value", value == null ? "" : value));
    }

    public String value() {
        return fields.getOrDefault("value", "");
    }
}
