package newability.ground.ui.nd.compass;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.IntConsumer;

/**
 * Draggable command-heading box that rotates along the compass arc.
 */
class CompassHeadingCommandSlider {

    private static final Color SELECTED_HEADING = Color.rgb(26, 215, 245, 0.95);
    private static final double HALF_ARC_LIMIT = 90.0;
    private static final double MIN_DRAG_DISTANCE = 4.0;

    private final Pane hitArea = new Pane();
    private final Runnable redrawAction;
    private final IntConsumer headingPreviewConsumer;
    private final IntConsumer headingConfirmConsumer;

    private double selectedRelativeAngle;
    private boolean selectedRelativeAngleInitialized;
    private double compassCenterX;
    private double compassCenterY;
    private double compassRadius;
    private double currentHeading;
    private double dragStartX;
    private double dragStartY;
    private boolean headingDragArmed;
    private boolean headingWasDragged;

    CompassHeadingCommandSlider(
            Runnable redrawAction,
            IntConsumer headingPreviewConsumer,
            IntConsumer headingConfirmConsumer) {
        this.redrawAction = redrawAction;
        this.headingPreviewConsumer = headingPreviewConsumer;
        this.headingConfirmConsumer = headingConfirmConsumer;
        hitArea.setManaged(false);
        hitArea.getStyleClass().add("heading-slider-hit-area");
        installDragHandlers();
    }

    Pane hitArea() {
        return hitArea;
    }

    void updateGeometry(double centerX, double centerY, double radius, double heading) {
        compassCenterX = centerX;
        compassCenterY = centerY;
        compassRadius = radius;
        currentHeading = heading;
        initializeSelectedRelativeAngle();
        hitArea.resizeRelocate(
                centerX - radius - 18.0,
                centerY - radius - 22.0,
                radius * 2.0 + 36.0,
                radius + 58.0);
    }

    void draw(GraphicsContext gc) {
        if (!isOnUpperCompass(selectedRelativeAngle)) {
            return;
        }

        double boxCenterX = pointX(compassCenterX, compassRadius - 24.0, selectedRelativeAngle);
        double boxCenterY = pointY(compassCenterY, compassRadius - 24.0, selectedRelativeAngle);
        double boxWidth = 104.0;
        double boxHeight = 30.0;

        gc.save();
        gc.translate(boxCenterX, boxCenterY);
        gc.rotate(selectedRelativeAngle);

        gc.setFill(Color.rgb(5, 20, 14, 0.74));
        gc.fillRoundRect(-boxWidth / 2.0, -boxHeight / 2.0, boxWidth, boxHeight, 6.0, 6.0);
        gc.setStroke(SELECTED_HEADING);
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(-boxWidth / 2.0, -boxHeight / 2.0, boxWidth, boxHeight, 6.0, 6.0);

        gc.setFill(SELECTED_HEADING);
        gc.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        gc.fillText("REL " + formatRelativeAngle(selectedRelativeAngle), -41.0, 5.0);
        gc.restore();
    }

    private void installDragHandlers() {
        // Same interaction split as ENAC DragController: press only stores the
        // origin; movement happens during drag, then release commits the value.
        hitArea.addEventHandler(MouseEvent.MOUSE_PRESSED, this::armHeadingDrag);
        hitArea.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::dragHeadingBox);
        hitArea.addEventHandler(MouseEvent.MOUSE_RELEASED, this::commitHeadingDrag);
    }

    private void armHeadingDrag(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        dragStartX = event.getX();
        dragStartY = event.getY();
        headingDragArmed = true;
        headingWasDragged = false;
        event.consume();
    }

    private void dragHeadingBox(MouseEvent event) {
        if (!headingDragArmed || !event.isPrimaryButtonDown()) {
            return;
        }

        double dx = event.getX() - dragStartX;
        double dy = event.getY() - dragStartY;
        if (!headingWasDragged && Math.hypot(dx, dy) < MIN_DRAG_DISTANCE) {
            event.consume();
            return;
        }

        headingWasDragged = true;
        updateSelectedHeadingFromMouse(event);
        previewSelectedHeading();
        event.consume();
    }

    private void commitHeadingDrag(MouseEvent event) {
        if (!headingDragArmed) {
            return;
        }

        if (!headingWasDragged) {
            headingDragArmed = false;
            event.consume();
            return;
        }

        updateSelectedHeadingFromMouse(event);
        headingDragArmed = false;
        headingWasDragged = false;
        confirmSelectedHeading();
        resetSelectedRelativeAngle();
        event.consume();
    }

    private void updateSelectedHeadingFromMouse(MouseEvent event) {
        Point2D point = hitArea.localToParent(event.getX(), event.getY());
        selectedRelativeAngle = relativeAngleFromCompassPoint(point.getX(), point.getY());
        redrawAction.run();
    }

    private void previewSelectedHeading() {
        if (headingPreviewConsumer != null) {
            headingPreviewConsumer.accept(absoluteSelectedHeading());
        }
    }

    private void confirmSelectedHeading() {
        if (headingConfirmConsumer != null) {
            headingConfirmConsumer.accept(absoluteSelectedHeading());
        }
    }

    private void resetSelectedRelativeAngle() {
        selectedRelativeAngle = 0.0;
        redrawAction.run();
    }

    private double relativeAngleFromCompassPoint(double x, double y) {
        double dx = x - compassCenterX;
        double dy = y - compassCenterY;
        double selectedAngle = Math.toDegrees(Math.atan2(dx, -dy));
        return Math.max(-HALF_ARC_LIMIT, Math.min(HALF_ARC_LIMIT, selectedAngle));
    }

    private void initializeSelectedRelativeAngle() {
        if (selectedRelativeAngleInitialized) {
            return;
        }
        selectedRelativeAngle = 0.0;
        selectedRelativeAngleInitialized = true;
    }

    private boolean isOnUpperCompass(double angle) {
        double normalized = normalizeSignedAngle(angle);
        return normalized >= -HALF_ARC_LIMIT && normalized <= HALF_ARC_LIMIT;
    }

    private double normalizeSignedAngle(double angle) {
        double normalized = angle % 360.0;
        if (normalized > 180.0) {
            normalized -= 360.0;
        } else if (normalized < -180.0) {
            normalized += 360.0;
        }
        return normalized;
    }

    private double pointX(double centerX, double radius, double angleDegrees) {
        return centerX + Math.sin(Math.toRadians(angleDegrees)) * radius;
    }

    private double pointY(double centerY, double radius, double angleDegrees) {
        return centerY - Math.cos(Math.toRadians(angleDegrees)) * radius;
    }

    private int absoluteSelectedHeading() {
        return normalizeHeadingToInt(currentHeading + selectedRelativeAngle);
    }

    private String formatRelativeAngle(double angle) {
        int rounded = (int) Math.round(Math.abs(angle));
        return String.format("%s%03d", angle < 0 ? "-" : "+", rounded);
    }

    private int normalizeHeadingToInt(double heading) {
        int rounded = (int) Math.round(normalizeHeading(heading));
        return rounded == 360 ? 0 : rounded;
    }

    private double normalizeHeading(double heading) {
        double normalized = heading % 360.0;
        return normalized < 0 ? normalized + 360.0 : normalized;
    }
}
