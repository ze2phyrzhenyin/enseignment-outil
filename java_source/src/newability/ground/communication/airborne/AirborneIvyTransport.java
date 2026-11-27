package newability.ground.communication.airborne;

import fr.dgac.ivy.Ivy;
import fr.dgac.ivy.IvyClient;
import fr.dgac.ivy.IvyException;
import fr.dgac.ivy.IvyMessageListener;
import newability.ground.communication.CommandRoute;
import newability.ground.communication.GroundTransport;
import newability.ground.communication.TransportMode;
import newability.ground.communication.UplinkOrder;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * IvyBus transport between the ground station and the airborne bridge.
 *
 * The payload is still the existing proxy frame format. Only the carrier moved
 * from a local TCP socket to Ivy messages.
 */
public class AirborneIvyTransport implements GroundTransport {

    private static final String DEFAULT_DOMAIN = "224.255.255.255:2010";
    private static final String GROUND_TO_AIR_PREFIX = "GroundToAir";
    private static final String AIR_TO_GROUND_PATTERN = "^AirToGround (.*)$";

    private final String ivyDomain;
    private final String appName;
    private final AirborneOrderFrameBuilder orderFrameBuilder = new AirborneOrderFrameBuilder();
    private final AirborneProxyFrameHandler frameHandler;
    private final Supplier<TransportMode> displayModeSupplier;
    private Consumer<String> statusListener = message -> {
    };

    private Ivy bus;

    public AirborneIvyTransport(
            SelfTraffic trafficModel,
            TargetBeaconModel targetBeaconModel,
            Supplier<TransportMode> displayModeSupplier) {
        this.ivyDomain = System.getProperty("ground.ivy.domain", DEFAULT_DOMAIN);
        this.appName = System.getProperty("ground.ivy.app.name", "GroundSystemV6.9");
        this.displayModeSupplier = displayModeSupplier;
        AirborneEventHandler eventHandler = new AirborneEventHandler(
                trafficModel, targetBeaconModel, this::publishStatus, displayModeSupplier);
        this.frameHandler = new AirborneProxyFrameHandler(eventHandler, this::publishStatus);
    }

    @Override
    public void start() throws Exception {
        stop();
        bus = new Ivy(appName, appName + " Ready", null);
        bus.bindMsg(AIR_TO_GROUND_PATTERN, new IvyMessageListener() {
            @Override
            public void receive(IvyClient client, String[] args) {
                if (args.length > 0) {
                    frameHandler.handleLine(args[0].trim());
                }
            }
        });
        bus.start(ivyDomain);
        sendFrame("HELLO|app=" + ProxyFrame.encode(appName));
        publishDisplayMode(displayModeSupplier.get());
        publishStatus("Airborne / Rejeu connected over Ivy | domain=" + ivyDomain);
    }

    @Override
    public void stop() {
        if (bus != null) {
            bus.stop();
            bus = null;
        }
    }

    @Override
    public String sendOrder(UplinkOrder order, CommandRoute route) throws Exception {
        if (bus == null) {
            throw new IvyException("Airborne Ivy transport is not connected.");
        }
        CommandRoute resolvedRoute = route == null ? CommandRoute.IVY : route;
        sendFrame(orderFrameBuilder.build(order, resolvedRoute));
        return "Order sent to Airborne over Ivy | route=" + resolvedRoute + " | kind=" + order.kind();
    }

    @Override
    public String modeDisplayName() {
        return TransportMode.IVY.displayName();
    }

    public void publishDisplayMode(TransportMode mode) {
        if (bus == null) {
            return;
        }
        try {
            TransportMode resolvedMode = mode == null ? TransportMode.IVY : mode;
            sendFrame("MODE|value=" + ProxyFrame.encode(resolvedMode.name()));
        } catch (Exception e) {
            publishStatus("Unable to publish display mode: " + e.getMessage());
        }
    }

    @Override
    public void setStatusListener(Consumer<String> statusListener) {
        this.statusListener = statusListener == null ? message -> {
        } : statusListener;
    }

    private synchronized void sendFrame(String frame) throws IvyException {
        if (bus == null) {
            throw new IvyException("Airborne Ivy transport is not connected.");
        }
        bus.sendMsg(GROUND_TO_AIR_PREFIX + " " + frame);
    }

    private void publishStatus(String message) {
        statusListener.accept(message);
    }
}
