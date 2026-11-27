package newability.airborne.rejeu.codec;

import newability.airborne.rejeu.model.RejeuEvent;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Decoder for raw Rejeu event lines.
 *
 * Regex stays close to the Rejeu text, which makes it easier to compare
 * groups with the console trace during debug.
 */
public class RejeuEventDecoder {

    private static final Pattern CLOCK_EVENT = Pattern.compile("^ClockEvent Time=(\\S+) Rate=(\\S+) Bs=(\\S+)$");
    private static final Pattern TRACK_MOVED_EVENT = Pattern.compile(
            "^TrackMovedEvent Flight=(\\d+) CallSign=(\\S+) Ssr=(\\S+) \\S+=\\S+ "
                    + "Layers=(\\S+) X=(\\S+) Y=(\\S+) Vx=(\\S+) Vy=(\\S+) "
                    + "Afl=(\\S+) Rate=(\\S+) Heading=(\\S+) GroundSpeed=(\\S+) "
                    + "Tendency=(\\S+) Time=(\\S+)$"
    );
    private static final Pattern PLAN_EVENT = Pattern.compile("^PlnEvent Flight=(\\d+) .* List=(.*)$");
    private static final Pattern REPORT_EVENT = Pattern.compile("^ReportEvent (\\S+) Result=(\\S+) Info=(\\S+) Order=(.*)$");
    private static final Pattern PLAN_REPLY = Pattern.compile("^Pln \\S+ Flight=(\\d+) .* List=(.*)$");

    public Optional<RejeuEvent> decode(String rawMessage) {
        Matcher matcher = CLOCK_EVENT.matcher(rawMessage);
        if (matcher.matches()) {
            return Optional.of(new RejeuEvent.ClockEventData(
                    matcher.group(1),
                    Double.parseDouble(matcher.group(2)),
                    Integer.parseInt(matcher.group(3))
            ));
        }

        matcher = TRACK_MOVED_EVENT.matcher(rawMessage);
        if (matcher.matches()) {
            // Same order as the Rejeu trace, easier for console checks.
            return Optional.of(new RejeuEvent.TrackMovedEventData(
                    Integer.parseInt(matcher.group(1)),
                    matcher.group(2),
                    matcher.group(3),
                    matcher.group(4),
                    Double.parseDouble(matcher.group(5)),
                    Double.parseDouble(matcher.group(6)),
                    Double.parseDouble(matcher.group(7)),
                    Double.parseDouble(matcher.group(8)),
                    Double.parseDouble(matcher.group(9)),
                    Double.parseDouble(matcher.group(10)),
                    Double.parseDouble(matcher.group(11)),
                    Double.parseDouble(matcher.group(12)),
                    matcher.group(13),
                    matcher.group(14)
            ));
        }

        matcher = PLAN_EVENT.matcher(rawMessage);
        if (matcher.matches()) {
            return Optional.of(new RejeuEvent.PlanEventData(
                    Integer.parseInt(matcher.group(1)),
                    matcher.group(2)
            ));
        }

        matcher = PLAN_REPLY.matcher(rawMessage);
        if (matcher.matches()) {
            return Optional.of(new RejeuEvent.PlanEventData(
                    Integer.parseInt(matcher.group(1)),
                    matcher.group(2)
            ));
        }

        matcher = REPORT_EVENT.matcher(rawMessage);
        if (matcher.matches()) {
            return Optional.of(new RejeuEvent.ReportEventData(
                    matcher.group(1),
                    matcher.group(2),
                    matcher.group(3),
                    matcher.group(4),
                    extractFlightIdFromOrder(matcher.group(4))
            ));
        }

        return Optional.empty();
    }

    private Integer extractFlightIdFromOrder(String order) {
        // ReportEvent keeps the original command with pipes; the flight id is inside it.
        String[] parts = order.split("\\|");
        if (parts.length >= 2) {
            try {
                return Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
