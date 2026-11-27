package newability.airborne.rejeu.codec;

import newability.airborne.rejeu.model.RejeuOutboundMessage;

public class RejeuOrderEncoder {

    private final int defaultFlightId;

    public RejeuOrderEncoder(int defaultFlightId) {
        this.defaultFlightId = defaultFlightId;
    }

    public RejeuOutboundMessage encodeAircraftDirect(Integer flightId, String beacon) {
        int resolvedFlightId = resolveFlightId(flightId);
        return new RejeuOutboundMessage(
                "AircraftDirect Flight=" + resolvedFlightId + " Beacon=" + requireValue(beacon, "Beacon name"),
                "AircraftDirect",
                resolvedFlightId
        );
    }

    public RejeuOutboundMessage encodeAircraftHeading(Integer flightId, String to, String by, String rate) {
        int resolvedFlightId = resolveFlightId(flightId);
        StringBuilder message = new StringBuilder("AircraftHeading Flight=")
                .append(resolvedFlightId)
                .append(" To=")
                .append(requireValue(to, "Heading target"));
        if (by != null && !by.isBlank()) {
            message.append(" By=").append(normalizeDirectionLabel(by));
        }
        if (rate != null && !rate.isBlank()) {
            message.append(" Rate=").append(rate);
        }
        return new RejeuOutboundMessage(message.toString(), "AircraftHeading", resolvedFlightId);
    }

    public RejeuOutboundMessage encodeAircraftLevel(Integer flightId, String level) {
        int resolvedFlightId = resolveFlightId(flightId);
        return new RejeuOutboundMessage(
                "AircraftLevel Flight=" + resolvedFlightId + " Level=" + requireValue(level, "Flight level"),
                "AircraftLevel",
                resolvedFlightId
        );
    }

    public RejeuOutboundMessage encodeAircraftSpeed(Integer flightId, String speed) {
        int resolvedFlightId = resolveFlightId(flightId);
        return new RejeuOutboundMessage(
                "AircraftSpeed Flight=" + resolvedFlightId + " Speed=" + requireValue(speed, "Speed"),
                "AircraftSpeed",
                resolvedFlightId
        );
    }

    private int resolveFlightId(Integer flightId) {
        return flightId == null ? defaultFlightId : flightId;
    }

    private String normalizeDirectionLabel(String direction) {
        if (direction.equalsIgnoreCase("left")) {
            return "Left";
        }
        if (direction.equalsIgnoreCase("right")) {
            return "Right";
        }
        throw new IllegalArgumentException("Turn direction must be Left or Right.");
    }

    private String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value;
    }
}
