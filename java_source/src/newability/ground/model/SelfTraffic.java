package newability.ground.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Stores the last aircraft state received from Airborne/Rejeu.
 *
 * The radar view and the parameter panel both bind to this model. Keeping one
 * shared source avoids copying values between UI components.
 */
public class SelfTraffic {

    private final StringProperty flightId = new SimpleStringProperty("-");
    private final StringProperty callSign = new SimpleStringProperty("-");
    private final StringProperty layers = new SimpleStringProperty("-");
    private final DoubleProperty x = new SimpleDoubleProperty(0);
    private final DoubleProperty y = new SimpleDoubleProperty(0);
    private final DoubleProperty vx = new SimpleDoubleProperty(0);
    private final DoubleProperty vy = new SimpleDoubleProperty(0);
    private final DoubleProperty afl = new SimpleDoubleProperty(0);
    private final DoubleProperty rate = new SimpleDoubleProperty(0);
    private final DoubleProperty heading = new SimpleDoubleProperty(0);
    private final DoubleProperty groundSpeed = new SimpleDoubleProperty(0);
    private final StringProperty tendency = new SimpleStringProperty("-");
    private final StringProperty time = new SimpleStringProperty("-");

    public StringProperty flightIdProperty() { return flightId; }
    public StringProperty callSignProperty() { return callSign; }
    public StringProperty layersProperty() { return layers; }
    public DoubleProperty xProperty() { return x; }
    public DoubleProperty yProperty() { return y; }
    public DoubleProperty vxProperty() { return vx; }
    public DoubleProperty vyProperty() { return vy; }
    public DoubleProperty aflProperty() { return afl; }
    public DoubleProperty rateProperty() { return rate; }
    public DoubleProperty headingProperty() { return heading; }
    public DoubleProperty groundSpeedProperty() { return groundSpeed; }
    public StringProperty tendencyProperty() { return tendency; }
    public StringProperty timeProperty() { return time; }

    // Reset the shared traffic state when the Airborne link restarts.
    public void reset() {
        flightId.set("N/A");
        callSign.set("N/A");
        layers.set("N/A");
        x.set(0);
        y.set(0);
        vx.set(0);
        vy.set(0);
        afl.set(0);
        rate.set(Double.NaN);
        heading.set(0);
        groundSpeed.set(0);
        tendency.set("N/A");
        time.set("N/A");
    }

    // Fill the model with one decoded TrackMovedEvent.
    public void updateFromIvy(
            int newFlightId,
            String newCallSign,
            String newLayers,
            double newX,
            double newY,
            double newVx,
            double newVy,
            double newAfl,
            double newRate,
            double newHeading,
            double newGroundSpeed,
            String newTendency,
            String newTime) {
        callSign.set(normalizeText(newCallSign));
        flightId.set(String.valueOf(newFlightId));
        layers.set(normalizeText(newLayers));
        x.set(newX);
        y.set(newY);
        vx.set(newVx);
        vy.set(newVy);
        afl.set(newAfl);
        rate.set(newRate);
        heading.set(newHeading);
        groundSpeed.set(newGroundSpeed);
        tendency.set(normalizeText(newTendency));
        time.set(normalizeText(newTime));
    }

    private String normalizeText(String value) {
        if (value == null || value.isBlank() || "--".equals(value.trim())) {
            return "N/A";
        }
        return value.trim();
    }
}
