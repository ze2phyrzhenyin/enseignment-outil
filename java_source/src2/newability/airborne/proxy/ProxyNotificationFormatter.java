package newability.airborne.proxy;

import newability.airborne.rejeu.model.RejeuEvent;

/**
 * Converts decoded Rejeu objects to proxy text frames.
 *
 * Stable text fields hide Java record changes from the ground station.
 */
public class ProxyNotificationFormatter {

    public String eventLine(RejeuEvent event) {
        // TrackMoved is handled first because it updates the navigation display most often.
        if (event instanceof RejeuEvent.TrackMovedEventData track) {
            return trackMovedLine(track);
        }
        if (event instanceof RejeuEvent.ClockEventData clock) {
            return ProxyFrame.line("EVENT", "type", "ClockEvent", "time", clock.time(), "rate", clock.rate(), "bs", clock.bigSpeed());
        }
        if (event instanceof RejeuEvent.PlanEventData plan) {
            return ProxyFrame.line("EVENT", "type", "PlnEvent", "flightId", plan.flightId(), "list", plan.routeList());
        }
        if (event instanceof RejeuEvent.ReportEventData report) {
            return ProxyFrame.line("REPORT", "agent", report.agent(), "result", report.result(),
                    "info", report.info(),
                    "summary", humanizeReportOrder(report.order()));
        }
        return "";
    }

    private String trackMovedLine(RejeuEvent.TrackMovedEventData track) {
        return ProxyFrame.line("EVENT",
                "type", "TrackMovedEvent", "source", "IVY", "flightId", track.flightId(), "callSign", track.callSign(),
                "ssr", track.ssr(), "layers", track.layers(),
                "x", track.x(), "y", track.y(), "vx", track.vx(), "vy", track.vy(),
                "afl", track.afl(), "rate", track.rate(), "heading", track.heading(),
                "groundSpeed", track.groundSpeed(), "tendency", track.tendency(), "time", track.time());
    }

    private String humanizeReportOrder(String order) {
        if (order == null || order.isBlank()) {
            return "";
        }
        String[] parts = order.split("\\|");
        return switch (parts[0]) {
            case "AircraftDirect" -> "Direct to " + part(parts, 2) + " (flight " + part(parts, 1) + ")";
            case "AircraftHeading" -> "Heading " + part(parts, 2) + " deg (flight " + part(parts, 1) + ")";
            case "AircraftLevel" -> "Flight level " + part(parts, 2) + " (flight " + part(parts, 1) + ")";
            case "AircraftSpeed" -> "Speed " + part(parts, 2) + " kt (flight " + part(parts, 1) + ")";
            default -> parts[0];
        };
    }

    private String part(String[] parts, int index) {
        return parts.length > index ? parts[index] : "?";
    }
}
