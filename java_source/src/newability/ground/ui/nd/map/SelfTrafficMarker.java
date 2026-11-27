package newability.ground.ui.nd.map;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import newability.ground.model.SelfTraffic;

/**
 * Fixed own-aircraft marker for the navigation display.
 *
 * The aircraft image stays nose-up while the map rotates around it.
 */
public class SelfTrafficMarker extends Pane {

    public SelfTrafficMarker(SelfTraffic model) {
        Image image = new Image(
                getClass().getResourceAsStream(
                        "/newability/ground/images/aircraft.png"
                )
        );
        ImageView aircraft = new ImageView(image);
        aircraft.setFitWidth(70);
        aircraft.setPreserveRatio(true);
        aircraft.setSmooth(true);
        aircraft.setCache(true);

        // Keep the image nose on the display origin as closely as possible. The
        // transparent margin in the PNG is small, so this is only a visual offset.
        aircraft.setTranslateX(-35);
        aircraft.setTranslateY(-1);

        // The marker is only a visual reference, so it must not block zoom.
        setMouseTransparent(true);
        getChildren().add(aircraft);
    }
}
