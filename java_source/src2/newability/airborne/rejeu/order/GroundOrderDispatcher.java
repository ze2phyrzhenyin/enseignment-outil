package newability.airborne.rejeu.order;

import fr.dgac.ivy.IvyException;
import newability.airborne.rejeu.codec.RejeuOrderEncoder;
import newability.airborne.rejeu.model.RejeuOutboundMessage;

import java.util.Map;

/**
 * Converts pilot order names from ground side to Rejeu commands.
 *
 * Mappings like AIRCRAFT_DIRECT stay here because the same names are used
 * by the ground command catalog.
 */
public class GroundOrderDispatcher {

    private final RejeuOrderEncoder commandEncoder;
    private final CommandSender commandSender;

    public GroundOrderDispatcher(
            RejeuOrderEncoder commandEncoder,
            CommandSender commandSender
    ) {
        this.commandEncoder = commandEncoder;
        this.commandSender = commandSender;
    }

    public String dispatch(String kind, Map<String, String> fields) throws IvyException {
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("Order kind is required.");
        }
        Map<String, String> safeFields = fields == null ? Map.of() : fields;
        return switch (kind) {
            case "AIRCRAFT_DIRECT" -> commandSender.send(commandEncoder.encodeAircraftDirect(null, firstValue(safeFields, "value")));
            case "AIRCRAFT_HEADING" -> commandSender.send(commandEncoder.encodeAircraftHeading(
                    null, field(safeFields, "To"), field(safeFields, "By"), field(safeFields, "Rate")));
            case "AIRCRAFT_LEVEL" -> commandSender.send(commandEncoder.encodeAircraftLevel(
                    null, firstValue(safeFields, "value")));
            case "AIRCRAFT_SPEED" -> commandSender.send(commandEncoder.encodeAircraftSpeed(
                    null, firstValue(safeFields, "value")));
            default -> throw new IllegalArgumentException("Unsupported ground order kind: " + kind);
        };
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

    @FunctionalInterface
    public interface CommandSender {
        String send(RejeuOutboundMessage message) throws IvyException;
    }
}
