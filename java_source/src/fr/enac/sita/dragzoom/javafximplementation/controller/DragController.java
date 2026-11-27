package fr.enac.sita.dragzoom.javafximplementation.controller;

import fr.enac.sita.dragzoom.javafximplementation.view.TranslatableHomotheticPane;
import javafx.event.EventHandler;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Drag Controller.
 * @author Nicolas Saporito - ENAC
 */
public class DragController {

    private double p0x;
    private double p0y;

    /**
     * Constructor.
     * @param widgetToDrag widget to control drag interaction on
     */
    public DragController(TranslatableHomotheticPane widgetToDrag) {

        widgetToDrag.addEventHandler(MouseEvent.MOUSE_PRESSED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    DragController.this.p0x = event.getX();
                    p0y = event.getY();
                    event.consume();
                }
            }
        });

        widgetToDrag.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.isPrimaryButtonDown()) {
                double p1x = event.getX();
                double p1y = event.getY();

                double dx = p1x - p0x;
                double dy = p1y - p0y;

                widgetToDrag.translate(dx, dy);
                event.consume();
            }
        });
    }
}
