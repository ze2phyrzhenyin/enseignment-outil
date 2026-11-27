package fr.enac.sita.dragzoom.javafximplementation.controller;

import fr.enac.sita.dragzoom.model.zoom.IDiffZoom;
import javafx.beans.property.DoubleProperty;

/**
 * Differentiated zoom controller.
 */
public class ZoomDiffController {

    public ZoomDiffController(DoubleProperty scale, IDiffZoom widgetToZoom) {
        scale.addListener((obs, oldVal, newVal) -> widgetToZoom.updateDiffZoom());
        widgetToZoom.updateDiffZoom();
    }
}
