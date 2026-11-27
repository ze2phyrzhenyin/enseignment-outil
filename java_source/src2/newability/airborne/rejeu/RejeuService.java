package newability.airborne.rejeu;

import fr.dgac.ivy.IvyException;
import newability.airborne.rejeu.codec.RejeuEventDecoder;
import newability.airborne.rejeu.codec.RejeuOrderEncoder;
import newability.airborne.rejeu.model.RejeuEvent;
import newability.airborne.rejeu.model.RejeuOutboundMessage;
import newability.airborne.rejeu.order.GroundOrderDispatcher;
import newability.airborne.ivy.IvySession;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Main bridge between Rejeu/Ivy and the ground proxy.
 *
 * Rejeu event handling and command dispatch stay together so the bridge
 * stays small.
 */
public class RejeuService {

    private static final long PLAN_SNAPSHOT_REFRESH_INTERVAL_MS = 1000L;
    private static final String AIRCRAFT_DIRECT_ORDER = "AircraftDirect";
    private static final String REPORT_OK = "OK";

    private final RejeuServiceConfig config;
    private final RejeuOrderEncoder commandEncoder;
    private final RejeuEventDecoder eventDecoder = new RejeuEventDecoder();
    private final IvySession ivySession;
    private final GroundOrderDispatcher groundOrders;
    private final List<RejeuListener> listeners = new CopyOnWriteArrayList<>();
    private long lastPlanSnapshotRefreshMillis;

    public RejeuService(RejeuServiceConfig config) {
        this.config = config;
        this.commandEncoder = new RejeuOrderEncoder(config.boundFlightId());
        this.ivySession = new IvySession(config.appName(), config.appName() + " Ready", config.ivyDomain());
        this.groundOrders = new GroundOrderDispatcher(
                commandEncoder,
                this::sendAndReturnRawText
        );
        this.ivySession.setRawMessageListener(this::handleRawMessage);
        this.ivySession.setStatusListener(this::notifyStatus);
    }

    public void connect() throws IvyException {
        ivySession.connect();
    }

    public void disconnect() {
        ivySession.disconnect();
    }

    public void subscribe(RejeuListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public String sendGroundOrder(String kind, Map<String, String> fields) throws IvyException {
        // Ground UI names are translated here into Rejeu command texts.
        return groundOrders.dispatch(kind, fields);
    }

    public void requestFlightPlanSnapshot() throws IvyException {
        sendFlightPlanSnapshotRequest(true);
    }

    private void refreshFlightPlanSnapshotIfNeeded(RejeuEvent event) {
        if (isAcceptedDirectOrderReport(event)) {
            try {
                sendFlightPlanSnapshotRequest(false);
            } catch (IvyException e) {
                notifyStatus("Flight plan refresh failed: " + e.getMessage());
            }
            return;
        }

        if (!(event instanceof RejeuEvent.TrackMovedEventData)
                && !(event instanceof RejeuEvent.ClockEventData)) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastPlanSnapshotRefreshMillis < PLAN_SNAPSHOT_REFRESH_INTERVAL_MS) {
            return;
        }

        lastPlanSnapshotRefreshMillis = now;
        try {
            sendFlightPlanSnapshotRequest(false);
        } catch (IvyException e) {
            notifyStatus("Flight plan refresh failed: " + e.getMessage());
        }
    }

    private boolean isAcceptedDirectOrderReport(RejeuEvent event) {
        if (!(event instanceof RejeuEvent.ReportEventData report)) {
            return false;
        }

        String result = report.result() == null ? "" : report.result();
        String order = report.order() == null ? "" : report.order();
        return REPORT_OK.equals(result) && order.startsWith(AIRCRAFT_DIRECT_ORDER + "|");
    }

    private void sendFlightPlanSnapshotRequest(boolean publishStatus) throws IvyException {
        String requestId = "GroundSync";
        RejeuOutboundMessage message = new RejeuOutboundMessage(
                "GetPln MsgName=" + requestId + " Flight=" + config.boundFlightId() + " From=now",
                "GetPln",
                config.boundFlightId()
        );
        ivySession.send(message);
        if (publishStatus) {
            notifyStatus("Requested current flight plan.");
        }
    }

    private RejeuOutboundMessage sendAndNotify(RejeuOutboundMessage message) throws IvyException {
        ivySession.send(message);
        notifyStatus("Sent command | " + message.rawText());
        return message;
    }

    private String sendAndReturnRawText(RejeuOutboundMessage message) throws IvyException {
        return sendAndNotify(message).rawText();
    }

    private void handleRawMessage(String rawMessage) {
        Optional<RejeuEvent> event = eventDecoder.decode(rawMessage);
        event.filter(this::acceptEvent).ifPresent(acceptedEvent -> {
            refreshFlightPlanSnapshotIfNeeded(acceptedEvent);
            notifyEvent(acceptedEvent);
        });
    }

    private boolean acceptEvent(RejeuEvent event) {
        Integer flightId = event.relatedFlightId();
        return flightId == null || flightId == config.boundFlightId();
    }

    private void notifyEvent(RejeuEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }

    private void notifyStatus(String status) {
        listeners.forEach(listener -> listener.onStatus(status));
    }

}
