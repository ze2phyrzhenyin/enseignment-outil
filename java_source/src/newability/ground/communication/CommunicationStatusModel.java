package newability.ground.communication;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * JavaFX status model shared by the transport banner and the parameter panel.
 */
public class CommunicationStatusModel {

    private static final String NO_ORDER_TEXT = "No packaged order yet.";

    private final StringProperty connectionStatus = new SimpleStringProperty("Disconnected");
    private final StringProperty commandAvailabilityStatus = new SimpleStringProperty("Order entry available");
    private final StringProperty recentOrderText = new SimpleStringProperty(NO_ORDER_TEXT);
    private final StringProperty commandExecutionStatus = new SimpleStringProperty("Sending not connected in Ground System V6.9.");

    public ReadOnlyStringProperty connectionStatusProperty() { return connectionStatus; }
    public ReadOnlyStringProperty commandAvailabilityStatusProperty() { return commandAvailabilityStatus; }
    public ReadOnlyStringProperty recentOrderTextProperty() { return recentOrderText; }
    public ReadOnlyStringProperty commandExecutionStatusProperty() { return commandExecutionStatus; }

    public void reset() {
        runOnFxThread(() -> {
            connectionStatus.set("Connecting to Airborne...");
            commandAvailabilityStatus.set("Waiting for proxy link.");
            commandExecutionStatus.set("Waiting for transport.");
        });
    }

    /**
     * Converts low-level transport text into stable labels for the JavaFX view.
     */
    public void publish(String message) {
        runOnFxThread(() -> {
            String safeMessage = message == null ? "" : message;
            String lower = safeMessage.toLowerCase();

            if (lower.contains("failed") || lower.contains("error") || lower.contains("disconnected")) {
                connectionStatus.set("Airborne link problem.");
                commandAvailabilityStatus.set("Unavailable.");
            } else if (lower.contains("connected")) {
                connectionStatus.set("Connected to Airborne proxy.");
                commandAvailabilityStatus.set("Ready to send orders.");
            } else if (safeMessage.startsWith("Rejeu command sent")
                    || safeMessage.startsWith("Command sent")) {
                commandExecutionStatus.set("Airborne acknowledged command reception.");
            }
        });
    }

    public void setRecentOrderText(String text) {
        runOnFxThread(() -> recentOrderText.set(text == null || text.isBlank() ? NO_ORDER_TEXT : text));
    }

    public void setCommandExecutionStatus(String text) {
        runOnFxThread(() -> commandExecutionStatus.set(text == null || text.isBlank() ? "No command status." : text));
    }

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }
}
