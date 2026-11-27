package newability.ground.communication.airborne;

import newability.ground.communication.UplinkOrder;
import newability.ground.communication.CommandRoute;

/**
 * Builds the one-line proxy frame used to send an optional uplink order.
 *
 * Values are URL-encoded because the frame itself uses '|' and '=' as
 * separators.
 */
class AirborneOrderFrameBuilder {

    String build(UplinkOrder order, CommandRoute route) {
        CommandRoute resolvedRoute = route == null ? CommandRoute.IVY : route;
        String frame = "ORDER|route=" + ProxyFrame.encode(resolvedRoute.name())
                + "|kind=" + ProxyFrame.encode(order.kind());
        for (java.util.Map.Entry<String, String> field : order.fields().entrySet()) {
            if (field.getValue() != null && !field.getValue().isBlank()) {
                frame += "|" + ProxyFrame.encode(field.getKey()) + "=" + ProxyFrame.encode(field.getValue());
            }
        }
        return frame;
    }
}
