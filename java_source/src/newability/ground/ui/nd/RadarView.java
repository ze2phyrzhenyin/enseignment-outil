package newability.ground.ui.nd;

import fr.enac.sita.visuradar.model.Airspace;
import fr.enac.sita.visuradar.model.IBaseMap;
import javafx.scene.layout.Pane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Translate;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;
import newability.ground.ui.nd.compass.CompassRoseOverlay;
import newability.ground.ui.nd.map.HeadingUpMapLayer;
import newability.ground.ui.nd.map.SelfTrafficMarker;

import java.util.function.IntConsumer;

/**
 * Main heading-up navigation display.
 *
 * The screen shell stays separate from moving map and zoom
 * behaviour live in smaller classes.
 */
public class RadarView extends Pane {

    private static final double DISPLAY_CENTER_Y_RATIO = 0.78;

    private final Pane contentPane;

    public RadarView(
            IBaseMap baseMap,
            Airspace airspace,
            SelfTraffic traffic,
            TargetBeaconModel targetBeacon,
            IntConsumer headingPreviewConsumer,
            IntConsumer headingConfirmConsumer) {
        this.contentPane = new Pane();

        Translate center = new Translate();
        center.xProperty().bind(widthProperty().divide(2));
        center.yProperty().bind(heightProperty().multiply(DISPLAY_CENTER_Y_RATIO));
        contentPane.getTransforms().add(center);

        HeadingUpMapLayer mapLayer = new HeadingUpMapLayer(baseMap, airspace, traffic, targetBeacon);
        addEventFilter(ScrollEvent.SCROLL, mapLayer::handleScroll);
        contentPane.getChildren().addAll(mapLayer, new SelfTrafficMarker(traffic));

        CompassRoseOverlay compass = new CompassRoseOverlay(traffic, headingPreviewConsumer, headingConfirmConsumer);
        compass.prefWidthProperty().bind(widthProperty());
        compass.prefHeightProperty().bind(heightProperty());
        getChildren().addAll(contentPane, compass);
        getStyleClass().add("radar-view");

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        setClip(clip);
    }
}
