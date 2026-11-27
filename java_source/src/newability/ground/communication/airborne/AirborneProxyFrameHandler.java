package newability.ground.communication.airborne;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Parses proxy frames and delegates normalized events to the ground models.
 */
class AirborneProxyFrameHandler {

    private final AirborneEventHandler eventHandler;
    private final Consumer<String> statusPublisher;

    AirborneProxyFrameHandler(
            AirborneEventHandler eventHandler,
            Consumer<String> statusPublisher) {
        this.eventHandler = eventHandler;
        this.statusPublisher = statusPublisher;
    }

    void handleLine(String line) {
        if (line.isEmpty()) {
            return;
        }

        ProxyFrame frame;
        try {
            frame = ProxyFrame.parse(line);
        } catch (IllegalArgumentException e) {
            publish("Airborne / Rejeu proxy parse error: " + e.getMessage());
            return;
        }

        switch (frame.name()) {
            case "LINK" -> publish("Airborne / Rejeu " + formatStatusFields("LINK", frame.fields()));
            case "ORDER_ACK" -> publish("Command sent | kind=" + frame.fields().get("kind")
                    + " | result=" + frame.fields().getOrDefault("result", ""));
            case "EVENT" -> eventHandler.handle(frame.fields());
            case "REPLY" -> publish(formatStatusFields("Rejeu reply", frame.fields()));
            case "REPORT" -> publish(formatStatusFields("Rejeu report", frame.fields()));
            case "ERR" -> publish("Airborne / Rejeu error: " + firstFieldValue(frame.fields()));
            default -> publish("Airborne / Rejeu proxy message | " + frame.name());
        }
    }

    private String formatStatusFields(String name, Map<String, String> fields) {
        StringBuilder status = new StringBuilder(name);
        fields.forEach((key, value) -> {
            if (value != null && !value.isBlank()) {
                status.append(" | ").append(key).append('=').append(value);
            }
        });
        return status.toString();
    }

    private String firstFieldValue(Map<String, String> fields) {
        String message = fields.get("message");
        if (message != null && !message.isBlank()) {
            return message;
        }
        return fields.values().stream()
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse("unknown error");
    }

    private void publish(String message) {
        statusPublisher.accept(message);
    }
}
