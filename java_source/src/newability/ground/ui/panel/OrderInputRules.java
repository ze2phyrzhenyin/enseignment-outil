package newability.ground.ui.panel;

import fr.enac.sita.visuradar.model.Airspace;
import newability.ground.communication.UplinkOrder;
import newability.ground.guidance.GuidanceOrderDraft;

import java.util.Map;

/**
 * Validation and formatting rules for the guidance order inputs.
 */
public class OrderInputRules {

    private static final int MIN_FLIGHT_LEVEL = 0;
    private static final int MAX_FLIGHT_LEVEL = 600;
    private static final int MIN_AIRCRAFT_SPEED_KT = 100;
    private static final int MAX_AIRCRAFT_SPEED_KT = 600;
    private static final int MIN_HEADING_DEG = 0;
    private static final int MAX_HEADING_DEG = 359;

    private final Airspace airspace;

    public OrderInputRules(Airspace airspace) {
        this.airspace = airspace;
    }

    public String validateHeading(String value) {
        return validateIntegerRange(value, MIN_HEADING_DEG, MAX_HEADING_DEG, "Heading");
    }

    public String validateSpeed(String value) {
        return validateIntegerRange(value, MIN_AIRCRAFT_SPEED_KT, MAX_AIRCRAFT_SPEED_KT, "Speed");
    }

    public String validateFlightLevel(String value) {
        return validateIntegerRange(normalizedFlightLevel(value), MIN_FLIGHT_LEVEL, MAX_FLIGHT_LEVEL, "Flight level");
    }

    public String validateBeacon(String value) {
        String beaconCode = normalizedBeacon(value);
        if (beaconCode.isBlank()) {
            return "Beacon required.";
        }
        if (!airspace.containsBeacon(beaconCode)) {
            return "Unknown beacon: " + beaconCode + ".";
        }
        return null;
    }

    public String normalizedFlightLevel(String value) {
        String safeValue = value == null ? "" : value.trim();
        return safeValue.toUpperCase().startsWith("FL") ? safeValue.substring(2).trim() : safeValue;
    }

    public String normalizedBeacon(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    public GuidanceOrderDraft headingDraft(int heading) {
        String value = formatHeading(heading);
        return new GuidanceOrderDraft(
                "HEADING",
                new UplinkOrder("AIRCRAFT_HEADING", Map.of("To", value)),
                "HEADING " + value + " deg",
                validateHeading(value));
    }

    public String formatHeading(int heading) {
        int normalized = heading % 360;
        if (normalized < 0) {
            normalized += 360;
        }
        return String.format("%03d", normalized);
    }

    private String validateIntegerRange(String value, int min, int max, String label) {
        if (value.isBlank()) {
            return label + " required.";
        }
        try {
            int number = Integer.parseInt(value);
            if (number < min || number > max) {
                return label + " must be between " + min + " and " + max + ".";
            }
        } catch (NumberFormatException e) {
            return label + " must be an integer.";
        }
        return null;
    }
}
