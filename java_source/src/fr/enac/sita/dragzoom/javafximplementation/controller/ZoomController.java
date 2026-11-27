package fr.enac.sita.dragzoom.javafximplementation.controller;

import fr.enac.sita.dragzoom.javafximplementation.view.TranslatableHomotheticPane;
import javafx.scene.input.ScrollEvent;

/**
 * Zoom controller.
 */
public class ZoomController {

    private static final double ZOOM_IN_FACTOR = 1.1;
    private static final double ZOOM_OUT_FACTOR = 0.9;

    /**
     * Constructor.
     * @param widgetToZoom widget to control zoom interaction on
     */
    public ZoomController(TranslatableHomotheticPane widgetToZoom) {

        widgetToZoom.addEventHandler(ScrollEvent.SCROLL, event -> {
            double mouseX = event.getX();
            double mouseY = event.getY();

            if (event.getDeltaY() > 0) {
                widgetToZoom.appendScale(ZOOM_IN_FACTOR, mouseX, mouseY);
            } else if (event.getDeltaY() < 0) {
                widgetToZoom.appendScale(ZOOM_OUT_FACTOR, mouseX, mouseY);
            }
        });
    }
}
