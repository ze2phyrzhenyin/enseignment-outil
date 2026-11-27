package newability.airborne.ivy;

import fr.dgac.ivy.Ivy;
import fr.dgac.ivy.IvyClient;
import fr.dgac.ivy.IvyException;
import fr.dgac.ivy.IvyMessageListener;
import newability.airborne.rejeu.model.RejeuOutboundMessage;

import java.util.function.Consumer;

/**
 * Small wrapper around the Ivy client.
 *
 * All Rejeu messages are bound in one place, so the rest of the code only
 * receives raw text lines and does not depend on Ivy callbacks.
 */
public class IvySession {

    private final String appName;
    private final String readyMessage;
    private final String domain;
    private Consumer<String> rawMessageListener = message -> {
    };
    private Consumer<String> statusListener = status -> {
    };
    private Ivy bus;

    public IvySession(String appName, String readyMessage, String domain) {
        this.appName = appName;
        this.readyMessage = readyMessage;
        this.domain = domain;
    }

    public void setRawMessageListener(Consumer<String> rawMessageListener) {
        this.rawMessageListener = rawMessageListener == null ? message -> {
        } : rawMessageListener;
    }

    public void setStatusListener(Consumer<String> statusListener) {
        this.statusListener = statusListener == null ? status -> {
        } : statusListener;
    }

    public void connect() throws IvyException {
        disconnect();
        bus = new Ivy(appName, readyMessage, null);
        bindRawMessage("^ClockEvent (.*)$", "ClockEvent ");
        bindRawMessage("^TrackMovedEvent (.*)$", "TrackMovedEvent ");
        bindRawMessage("^TrackDiedEvent (.*)$", "TrackDiedEvent ");
        bindRawMessage("^PlnEvent (.*)$", "PlnEvent ");
        bindRawMessage("^TrajectoryUpdateEvent (.*)$", "TrajectoryUpdateEvent ");
        bindRawMessage("^ReportEvent (.*)$", "ReportEvent ");
        bindRawMessage("^RangeUpdateEvent (.*)$", "RangeUpdateEvent ");
        bindRawMessage("^EndTransmissionEvent (.*)$", "EndTransmissionEvent ");
        bindRawMessage("^Position (.*)$", "Position ");
        bindRawMessage("^Pln (.*)$", "Pln ");
        bindRawMessage("^Trajectory (.*)$", "Trajectory ");
        bindRawMessage("^Track (.*)$", "Track ");
        bindRawMessage("^Range (.*)$", "Range ");
        bindRawMessage("^ClockDatas (.*)$", "ClockDatas ");
        bus.start(domain);
        statusListener.accept("Ivy connected | domain=" + domain);
    }

    public void disconnect() {
        if (bus != null) {
            bus.stop();
            bus = null;
        }
    }

    public void send(RejeuOutboundMessage message) throws IvyException {
        if (bus == null) {
            throw new IvyException("Ivy session is not connected.");
        }
        bus.sendMsg(message.rawText());
    }

    private void bindRawMessage(String pattern, String prefix) throws IvyException {
        bus.bindMsg(pattern, new IvyMessageListener() {
            @Override
            public void receive(IvyClient client, String[] args) {
                rawMessageListener.accept(prefix + args[0]);
            }
        });
    }
}
