package newability.ground.ui.nd.map;

import fr.enac.sita.dragzoom.javafximplementation.view.TranslatableHomotheticPane;
import javafx.scene.Cursor;
import javafx.scene.input.ScrollEvent;

/**
 * Handles wheel zoom for the navigation display.
 *
 * The zoom pivot is always the aircraft/map origin. This keeps the aircraft
 * fixed on the screen instead of letting the map drift toward the mouse cursor.
 */
public class AircraftCenteredZoomController {

    private static final double MIN_ZOOM = 0.2;
    private static final double MAX_ZOOM = 12.0;
    private static final double ZOOM_STEP = 1.1;

    private final TranslatableHomotheticPane interactionPane;
    private final HeadingUpMapLayer mapLayer;

    public AircraftCenteredZoomController(TranslatableHomotheticPane interactionPane, HeadingUpMapLayer mapLayer) {
        this.interactionPane = interactionPane;
        this.mapLayer = mapLayer;
    }

    public void install() {
        interactionPane.setCursor(Cursor.DEFAULT);
        interactionPane.setPickOnBounds(true);
        interactionPane.addEventHandler(ScrollEvent.SCROLL, this::handleScroll);
    }

    public void handleScroll(ScrollEvent event) {
        double delta = event.getDeltaY();
        if (delta == 0.0) {
            return;
        }

        double factor = Math.pow(ZOOM_STEP, delta / 40.0);
        double currentScale = interactionPane.getScale();
        double nextScale = clamp(currentScale * factor, MIN_ZOOM, MAX_ZOOM);
        if (Math.abs(nextScale - currentScale) < 0.000001) {
            event.consume();
            return;
        }

        interactionPane.replaceScale(nextScale, 0.0, 0.0);
        mapLayer.updateDifferentiatedZoom();
        event.consume();
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
