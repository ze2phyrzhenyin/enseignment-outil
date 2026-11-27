package newability.airborne.rejeu;

import newability.airborne.rejeu.model.RejeuEvent;

/**
 * Listener boundary between the airborne service and the proxy server.
 *
 * The service publishes status and decoded events without knowing the final display.
 */
public interface RejeuListener {

    default void onEvent(RejeuEvent event) {
    }

    default void onStatus(String status) {
    }
}
