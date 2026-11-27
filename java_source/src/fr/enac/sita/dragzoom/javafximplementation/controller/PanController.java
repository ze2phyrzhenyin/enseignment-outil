package fr.enac.sita.dragzoom.javafximplementation.controller;

import fr.enac.sita.dragzoom.javafximplementation.view.TranslatableHomotheticPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Pan Controller.
 * @author Nicolas Saporito - ENAC
 */
public class PanController {
    private double p0x;
    private double p0y;

    /**
     * Constructor.
     * @param widgetToDrag widget to control drag interaction on
     */
    public PanController(TranslatableHomotheticPane widgetToDrag) {

        widgetToDrag.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                p0x = event.getX();
                p0y = event.getY();
            }
        });

        widgetToDrag.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.isPrimaryButtonDown()) {
                double p1x = event.getX();
                double p1y = event.getY();

                double dx = p1x - p0x;
                double dy = p1y - p0y;

                widgetToDrag.translate(dx, dy);
            }
        });
    }
}
