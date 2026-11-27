package newability.ground.ui.nd.map;

import fr.enac.sita.dragzoom.javafximplementation.view.TranslatableHomotheticPane;
import fr.enac.sita.visuradar.model.Airspace;
import fr.enac.sita.visuradar.model.IBaseMap;
import fr.enac.sita.visuradar.model.IBeacon;
import javafx.scene.layout.Pane;
import javafx.scene.Node;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * World-coordinate layer of the heading-up navigation display.
 *
 * The background map, beacon positions and target line rotate together so the
 * current aircraft heading points upward. Each beacon then counter-rotates its
 * own icon and text, so the labels remain horizontal for the student operator.
 */
public class HeadingUpMapLayer extends Pane {

    public static final double DEFAULT_ZOOM = 2.5;
    private static final double HEADING_RAY_LENGTH = 260.0;
    private static final String ACTIVE_TARGET_LINE_PROPERTY = "activeTargetLine";
    private static final String HEADING_RAY_LINE_PROPERTY = "headingRayLine";

    private final TranslatableHomotheticPane interactionPane = new TranslatableHomotheticPane();
    private final Pane rotationPane = new Pane();
    private final Pane worldPane = new Pane();
    private final Pane flightPlanPane = new Pane();
    private final List<BeaconView> beaconViews = new ArrayList<>();
    private final Map<String, BeaconView> beaconViewsByCode = new HashMap<>();
    private final Airspace airspace;
    private final SelfTraffic traffic;
    private final TargetBeaconModel targetBeacon;
    private final BaseMapView baseMapView;
    private final AircraftCenteredZoomController zoomController;

    public HeadingUpMapLayer(IBaseMap baseMap, Airspace airspace, SelfTraffic traffic, TargetBeaconModel targetBeacon) {
        this.airspace = airspace;
        this.traffic = traffic;
        this.targetBeacon = targetBeacon;
        this.baseMapView = new BaseMapView(baseMap, interactionPane.scaleProperty());

        buildMapAndBeacons();
        installWorldTransforms();
        installTargetListeners();

        interactionPane.replaceScale(DEFAULT_ZOOM);
        interactionPane.getChildren().add(rotationPane);
        getChildren().add(interactionPane);

        updateTargetOverlay();
        updateDifferentiatedZoom();
        zoomController = new AircraftCenteredZoomController(interactionPane, this);
        zoomController.install();
    }

    public void handleScroll(ScrollEvent event) {
        zoomController.handleScroll(event);
    }

    public void updateDifferentiatedZoom() {
        double scale = interactionPane.getScale();
        baseMapView.updateDiffZoom();
        for (BeaconView beaconView : beaconViews) {
            beaconView.updateDisplayScale(scale);
        }
        updateTargetLineScale();
    }

    private void buildMapAndBeacons() {
        // Draw the route layer in the same world pane as the beacons so the
        // line and beacon positions receive the same transforms.
        worldPane.getChildren().addAll(baseMapView, flightPlanPane);
        for (IBeacon beacon : airspace.getPublishedBeacons()) {
            BeaconView beaconView = new BeaconView(beacon, traffic.headingProperty());
            beaconViews.add(beaconView);
            beaconViewsByCode.put(beaconView.beaconCode(), beaconView);
            worldPane.getChildren().add(beaconView);
        }

        rotationPane.getChildren().add(worldPane);
    }

    private void installWorldTransforms() {
        worldPane.getTransforms().add(createTrafficTranslation());

        Rotate worldRotate = new Rotate();
        worldRotate.angleProperty().bind(traffic.headingProperty().multiply(-1));
        worldRotate.setPivotX(0);
        worldRotate.setPivotY(0);
        rotationPane.getTransforms().add(worldRotate);
    }

    private Translate createTrafficTranslation() {
        Translate translation = new Translate();
        translation.xProperty().bind(traffic.xProperty().multiply(-1));
        translation.yProperty().bind(traffic.yProperty());
        return translation;
    }

    private void installTargetListeners() {
        targetBeacon.targetBeaconCodeProperty().addListener((observable, oldValue, newValue) -> updateTargetOverlay());
        targetBeacon.previousTargetBeaconCodeProperty().addListener((observable, oldValue, newValue) -> updateTargetOverlay());
        targetBeacon.commandedHeadingProperty().addListener((observable, oldValue, newValue) -> updateTargetOverlay());
        traffic.xProperty().addListener((observable, oldValue, newValue) -> updateTargetOverlay());
        traffic.yProperty().addListener((observable, oldValue, newValue) -> updateTargetOverlay());
    }

    private void updateTargetOverlay() {
        flightPlanPane.getChildren().clear();
        beaconViews.forEach(beaconView -> beaconView.setHighlighted(false));

        String previousTargetCode = targetBeacon.previousTargetBeaconCode();
        String targetCode = targetBeacon.targetBeaconCode();
        if (!previousTargetCode.equals(targetCode)) {
            addTargetLine(previousTargetCode, false);
        }

        if (!addTargetLine(targetCode, true)) {
            addHeadingRay();
        }
    }

    private boolean addTargetLine(String targetCode, boolean active) {
        IBeacon target = airspace.getBeaconsByNameMap().get(targetCode);
        if (target == null) {
            return false;
        }

        BeaconView targetView = beaconViewsByCode.get(targetCode);
        if (active && targetView != null) {
            targetView.setHighlighted(true);
        }

        Line targetLine = createTargetLine(
                traffic.xProperty().get(),
                -traffic.yProperty().get(),
                target.getX(),
                target.getY(),
                active
        );
        flightPlanPane.getChildren().add(targetLine);
        if (active && targetView != null) {
            targetView.toFront();
        }
        return true;
    }

    private void addHeadingRay() {
        double heading = targetBeacon.commandedHeading();
        if (Double.isNaN(heading)) {
            return;
        }

        double startX = traffic.xProperty().get();
        double startY = -traffic.yProperty().get();
        double headingRadians = Math.toRadians(heading);
        double endX = startX + Math.sin(headingRadians) * HEADING_RAY_LENGTH;
        double endY = startY - Math.cos(headingRadians) * HEADING_RAY_LENGTH;
        flightPlanPane.getChildren().add(createHeadingRayLine(startX, startY, endX, endY));
    }

    private Line createTargetLine(double startX, double startY, double endX, double endY, boolean active) {
        Line targetLine = new Line(startX, startY, endX, endY);
        double scale = interactionPane.getScale();
        targetLine.getProperties().put(ACTIVE_TARGET_LINE_PROPERTY, active);
        targetLine.setStroke(Color.rgb(255, 231, 92));
        targetLine.setStrokeWidth((active ? 3.0 : 2.0) / scale);
        if (!active) {
            targetLine.setOpacity(0.75);
            targetLine.getStrokeDashArray().setAll(14.0 / scale, 9.0 / scale);
        }
        return targetLine;
    }

    private Line createHeadingRayLine(double startX, double startY, double endX, double endY) {
        Line headingRay = new Line(startX, startY, endX, endY);
        double scale = interactionPane.getScale();
        headingRay.getProperties().put(HEADING_RAY_LINE_PROPERTY, Boolean.TRUE);
        headingRay.setStroke(Color.rgb(26, 215, 245, 0.95));
        headingRay.setStrokeWidth(3.0 / scale);
        return headingRay;
    }

    private void updateTargetLineScale() {
        double scale = interactionPane.getScale();
        for (Node node : flightPlanPane.getChildren()) {
            if (!(node instanceof Line line)) {
                continue;
            }

            if (Boolean.TRUE.equals(line.getProperties().get(HEADING_RAY_LINE_PROPERTY))) {
                line.setStrokeWidth(3.0 / scale);
                continue;
            }

            boolean active = Boolean.TRUE.equals(line.getProperties().get(ACTIVE_TARGET_LINE_PROPERTY));
            line.setStrokeWidth((active ? 3.0 : 2.0) / scale);
            if (!active) {
                line.getStrokeDashArray().setAll(14.0 / scale, 9.0 / scale);
            }
        }
    }
}
