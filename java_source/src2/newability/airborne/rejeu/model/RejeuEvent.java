package newability.airborne.rejeu.model;

/**
 * Decoded Rejeu event model.
 *
 * Flight id stays optional because not every Rejeu event carries one.
 */
public interface RejeuEvent {

    String messageType();

    default Integer relatedFlightId() {
        return null;
    }

    record ClockEventData(
            String time,
            double rate,
            int bigSpeed
    ) implements RejeuEvent {
        @Override
        public String messageType() {
            return "ClockEvent";
        }
    }

    record TrackMovedEventData(
            int flightId,
            String callSign,
            String ssr,
            String layers,
            double x,
            double y,
            double vx,
            double vy,
            double afl,
            double rate,
            double heading,
            double groundSpeed,
            String tendency,
            String time
    ) implements RejeuEvent {
        @Override
        public String messageType() {
            return "TrackMovedEvent";
        }

        @Override
        public Integer relatedFlightId() {
            return flightId;
        }
    }

    record PlanEventData(
            int flightId,
            String routeList
    ) implements RejeuEvent {
        @Override
        public String messageType() {
            return "PlnEvent";
        }

        @Override
        public Integer relatedFlightId() {
            return flightId;
        }
    }

    record ReportEventData(
            String agent,
            String result,
            String info,
            String order,
            Integer flightId
    ) implements RejeuEvent {
        @Override
        public String messageType() {
            return "ReportEvent";
        }

        @Override
        public Integer relatedFlightId() {
            return flightId;
        }
    }
}
