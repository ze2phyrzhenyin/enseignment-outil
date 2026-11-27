package newability.ground.communication;

/**
 * Command uplink routes available from the ground station.
 */
public enum CommandRoute {
    IVY("Ivy / Rejeu"),
    ARDUINO("Arduino / WUCAM");

    private final String displayName;

    CommandRoute(String displayName) {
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
