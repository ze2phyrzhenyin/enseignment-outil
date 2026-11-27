package newability.airborne.rejeu;

import newability.airborne.rejeu.model.RejeuEvent;

final class RejeuStateCache {

    private volatile Double latestHeading;

    void updateFrom(RejeuEvent event) {
        if (event instanceof RejeuEvent.TrackMovedEventData trackMovedEvent) {
            latestHeading = trackMovedEvent.heading();
        }
    }

    Double latestHeading() {
        return latestHeading;
    }
}
