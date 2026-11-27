package newability.ground.ui.nd.compass;

import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import newability.ground.model.SelfTraffic;

import java.util.function.IntConsumer;

/**
 * Heading-up compass card drawn over the navigation display.
 *
 * The compass is an overlay, so it stays readable while the map below is moved
 * and rotated around the aircraft symbol.
 */
public class CompassRoseOverlay extends Pane {

    private static final Color COMPASS_YELLOW = Color.rgb(255, 236, 88, 0.96);
    private static final Color COMPASS_DIM = Color.rgb(255, 236, 88, 0.70);
    private static final Color HEADING_BUG = Color.rgb(255, 231, 92, 0.95);
    private static final double SIDE_SAFE_AREA = 18.0;
    private static final double DISPLAY_CENTER_Y_RATIO = 0.78;
    private static final double HALF_ARC_LIMIT = 90.0;

    private final Canvas canvas = new Canvas();
    private final CompassHeadingCommandSlider headingCommandSlider;
    private final SelfTraffic traffic;

    public CompassRoseOverlay(
            SelfTraffic traffic,
            IntConsumer headingPreviewConsumer,
            IntConsumer headingConfirmConsumer) {
        this.traffic = traffic;
        this.headingCommandSlider = new CompassHeadingCommandSlider(
                this::redraw, headingPreviewConsumer, headingConfirmConsumer);
        setPickOnBounds(false);
        canvas.setMouseTransparent(true);
        getChildren().addAll(canvas, headingCommandSlider.hitArea());
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        ChangeListener<Object> redrawListener = (observable, oldValue, newValue) -> redraw();
        widthProperty().addListener(redrawListener);
        heightProperty().addListener(redrawListener);
        traffic.headingProperty().addListener(redrawListener);
    }

    private void redraw() {
        double width = getWidth();
        double height = getHeight();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (width <= 0 || height <= 0) {
            return;
        }

        double centerX = width / 2.0;
        double centerY = height * DISPLAY_CENTER_Y_RATIO;
        double radius = compassRadius(width, height, centerY);
        double heading = normalizeHeading(traffic.headingProperty().get());
        headingCommandSlider.updateGeometry(centerX, centerY, radius, heading);

        drawCompassCard(gc, centerX, centerY, radius, heading);
        drawLubberLine(gc, centerX, centerY, radius, heading);
        headingCommandSlider.draw(gc);
    }

    private void drawCompassCard(GraphicsContext gc, double centerX, double centerY, double radius, double heading) {
        gc.setStroke(COMPASS_DIM);
        gc.setLineWidth(2.0);
        drawArc(gc, centerX, centerY, radius, -HALF_ARC_LIMIT, HALF_ARC_LIMIT);

        for (int degrees = 0; degrees < 360; degrees += 5) {
            double cardAngle = degrees - heading;
            if (!isOnUpperCompass(cardAngle)) {
                continue;
            }
            double length = tickLength(degrees, radius);
            double outerX = pointX(centerX, radius, cardAngle);
            double outerY = pointY(centerY, radius, cardAngle);
            double innerX = pointX(centerX, radius - length, cardAngle);
            double innerY = pointY(centerY, radius - length, cardAngle);

            gc.setStroke(degrees % 30 == 0 ? COMPASS_YELLOW : COMPASS_DIM);
            gc.setLineWidth(degrees % 30 == 0 ? 2.8 : 1.3);
            gc.strokeLine(innerX, innerY, outerX, outerY);
        }

        drawMajorDegreeLabels(gc, centerX, centerY, radius, heading);
    }

    private void drawMajorDegreeLabels(GraphicsContext gc, double centerX, double centerY, double radius, double heading) {
        gc.setFill(COMPASS_YELLOW);
        gc.setFont(Font.font("Verdana", FontWeight.BOLD, 22));
        drawCenteredTextIfVisible(gc, "360", centerX, centerY, radius * 0.82, 0 - heading);
        drawCenteredTextIfVisible(gc, "90", centerX, centerY, radius * 0.82, 90 - heading);
        drawCenteredTextIfVisible(gc, "180", centerX, centerY, radius * 0.82, 180 - heading);
        drawCenteredTextIfVisible(gc, "0", centerX, centerY, radius * 0.82, 270 - heading);
    }

    private void drawLubberLine(GraphicsContext gc, double centerX, double centerY, double radius, double heading) {
        double topY = centerY - radius;
        double headingBoxY = Math.max(8.0, topY - 42.0);
        gc.setStroke(HEADING_BUG);
        gc.setLineWidth(4.0);
        gc.strokeLine(centerX, topY + 6, centerX, topY + 46);

        gc.setFill(Color.rgb(5, 20, 14, 0.78));
        gc.fillRoundRect(centerX - 52, headingBoxY, 104, 40, 6, 6);
        gc.setStroke(HEADING_BUG);
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(centerX - 52, headingBoxY, 104, 40, 6, 6);

        gc.setFill(HEADING_BUG);
        gc.setFont(Font.font("Verdana", FontWeight.BOLD, 28));
        gc.fillText(formatHeading(heading), centerX - 31, headingBoxY + 30);
    }

    private double compassRadius(double width, double height, double centerY) {
        double horizontalLimit = width / 2.0 - SIDE_SAFE_AREA;
        double topLimit = centerY - SIDE_SAFE_AREA;
        double fittedRadius = Math.min(horizontalLimit, topLimit);
        return Math.max(70.0, fittedRadius);
    }

    private double tickLength(int degrees, double radius) {
        if (degrees % 30 == 0) {
            return radius * 0.115;
        }
        if (degrees % 10 == 0) {
            return radius * 0.078;
        }
        return radius * 0.045;
    }

    private void drawCenteredText(GraphicsContext gc, String text, double centerX, double centerY, double radius, double angle) {
        double x = pointX(centerX, radius, angle) - text.length() * 6.2;
        double y = pointY(centerY, radius, angle) + 7.0;
        gc.fillText(text, x, y);
    }

    private void drawCenteredTextIfVisible(GraphicsContext gc, String text, double centerX, double centerY, double radius, double angle) {
        if (isOnUpperCompass(angle)) {
            drawCenteredText(gc, text, centerX, centerY, radius, angle);
        }
    }

    private void drawArc(GraphicsContext gc, double centerX, double centerY, double radius, double fromAngle, double toAngle) {
        double previousX = pointX(centerX, radius, fromAngle);
        double previousY = pointY(centerY, radius, fromAngle);
        for (double angle = fromAngle + 2.0; angle <= toAngle; angle += 2.0) {
            double x = pointX(centerX, radius, angle);
            double y = pointY(centerY, radius, angle);
            gc.strokeLine(previousX, previousY, x, y);
            previousX = x;
            previousY = y;
        }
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

    private double normalizeHeading(double heading) {
        double normalized = heading % 360.0;
        return normalized < 0 ? normalized + 360.0 : normalized;
    }

    private String formatHeading(double heading) {
        int rounded = (int) Math.round(normalizeHeading(heading));
        if (rounded == 360) {
            rounded = 0;
        }
        return String.format("%03d", rounded);
    }
}
