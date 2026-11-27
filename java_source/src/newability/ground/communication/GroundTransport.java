package newability.ground.communication;

import java.util.function.Consumer;

/**
 * Minimal transport contract used by the communication manager.
 *
 * The UI does not need to know if the connection uses Ivy directly or the local
 * Airborne proxy. It only starts the transport, stops it, sends an optional
 * order, and receives status messages.
 */
public interface GroundTransport {

    // Prepare the transport so the UI can start using it.
    void start() throws Exception;

    void stop();

    // Send one order and return a short status message for the UI.
    String sendOrder(UplinkOrder order, CommandRoute route) throws Exception;

    String modeDisplayName();

    void setStatusListener(Consumer<String> statusListener);
}
