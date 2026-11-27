package newability.ground.communication;

/**
 * Active system used for display data and command uplink.
 */
public enum TransportMode {
    IVY("Airborne / Rejeu"),
    ARDUINO("Arduino / WUCAM");

    private final String displayName;

    TransportMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
