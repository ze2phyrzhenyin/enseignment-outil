package newability.ground.ui.nd.map;

import fr.enac.sita.visuradar.model.IBeacon;
import javafx.beans.value.ObservableNumberValue;
import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.text.Text;


/**
 * Draws one beacon marker and its text label on the navigation display.
 *
 * Keeps the beacon position in map coordinates, but compensates the icon size
 * so the display stays readable while zooming.
 */
public class BeaconView extends Pane {

    private static final Color BEACON_BLUE = Color.rgb(60, 210, 255);
    private static final Color BEACON_TEXT = Color.rgb(220, 220, 220);

    private final IBeacon beacon;
    private final Pane displayPane = new Pane();
    private final Polygon triangle;
    private final Text label;
    private final Scale displayScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final Scale triangleHighlightScale = new Scale(1.0, 1.0, 0.0, 0.0);

    public BeaconView(IBeacon beacon) {
        this(beacon, null);
    }

    public BeaconView(IBeacon beacon, ObservableNumberValue heading) {
        this.beacon = beacon;

        triangle = new Polygon();
        
        triangle.getPoints().addAll(new Double[]{
             0.0,  0.0,
            -4.0,  8.0,
             4.0,  8.0
        });
        triangle.setFill(BEACON_BLUE);
        triangle.setStroke(Color.rgb(8, 104, 132));
        triangle.setStrokeWidth(0.8);
        triangle.getTransforms().add(triangleHighlightScale);

        label = new Text(beacon.getCode());
        label.setFill(BEACON_TEXT);
        label.getStyleClass().add("beacon-label");

        Bounds labelBounds = label.getBoundsInLocal();
        double labelWidth = labelBounds.getWidth();
        
        label.setX(-labelWidth / 2);
        label.setY(18);

        displayPane.getChildren().addAll(triangle, label);
        displayPane.getTransforms().add(displayScale);
        if (heading != null) {
            // Counter-rotate around the beacon point itself. Node.rotateProperty()
            // uses the node center as pivot, which moves the triangle away from
            // the line endpoint as soon as the aircraft heading changes.
            Rotate keepLabelHorizontal = new Rotate(0.0, 0.0, 0.0);
            keepLabelHorizontal.angleProperty().bind(heading);
            displayPane.getTransforms().add(keepLabelHorizontal);
        }
        this.getChildren().add(displayPane);

        this.setLayoutX(beacon.getX());
        this.setLayoutY(beacon.getY());
    }

    public String beaconCode() {
        return beacon.getCode();
    }

    public void setHighlighted(boolean highlighted) {
        if (highlighted) {
            triangle.setFill(Color.rgb(0, 255, 170));
            triangleHighlightScale.setX(1.5);
            triangleHighlightScale.setY(1.5);
            label.setFill(Color.rgb(220, 220, 220, 0.85));
            toFront();
        } else {
            triangle.setFill(BEACON_BLUE);
            triangleHighlightScale.setX(1.0);
            triangleHighlightScale.setY(1.0);
            label.setFill(BEACON_TEXT);
        }
    }

    public void updateDisplayScale(double mapScale) {
        if (mapScale <= 0.0) {
            return;
        }

        double correctedScale = 1.0 / mapScale;
        displayScale.setX(correctedScale);
        displayScale.setY(correctedScale);
    }
}
