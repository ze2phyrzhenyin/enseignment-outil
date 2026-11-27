package newability.ground.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Shared target state for the parameter panel and navigation display.
 */
public class TargetBeaconModel {

    private final StringProperty targetBeaconCode = new SimpleStringProperty("N/A");
    private final StringProperty previousTargetBeaconCode = new SimpleStringProperty("N/A");
    private final DoubleProperty commandedHeading = new SimpleDoubleProperty(Double.NaN);
    private boolean manualGuidanceSelected;

    public ReadOnlyStringProperty targetBeaconCodeProperty() {
        return targetBeaconCode;
    }

    public ReadOnlyStringProperty previousTargetBeaconCodeProperty() {
        return previousTargetBeaconCode;
    }

    public ReadOnlyDoubleProperty commandedHeadingProperty() {
        return commandedHeading;
    }

    public String targetBeaconCode() {
        return targetBeaconCode.get();
    }

    public String previousTargetBeaconCode() {
        return previousTargetBeaconCode.get();
    }

    public double commandedHeading() {
        return commandedHeading.get();
    }

    public void clear() {
        manualGuidanceSelected = false;
        targetBeaconCode.set("N/A");
        previousTargetBeaconCode.set("N/A");
        commandedHeading.set(Double.NaN);
    }

    public void setDirectTarget(String beaconCode) {
        String directTargetCode = normalizedBeaconCode(beaconCode);
        if ("N/A".equals(directTargetCode)) {
            return;
        }

        String currentTargetCode = normalizedBeaconCode(targetBeaconCode.get());
        if (isKnownBeaconTarget(currentTargetCode) && !currentTargetCode.equals(directTargetCode)) {
            previousTargetBeaconCode.set(currentTargetCode);
        }
        targetBeaconCode.set(directTargetCode);
        commandedHeading.set(Double.NaN);
        manualGuidanceSelected = true;
    }

    public void setHeadingTarget(String headingText) {
        double heading = normalizedHeading(headingText);
        if (Double.isNaN(heading)) {
            return;
        }

        String currentTargetCode = normalizedBeaconCode(targetBeaconCode.get());
        if (isKnownBeaconTarget(currentTargetCode)) {
            previousTargetBeaconCode.set(currentTargetCode);
        }
        targetBeaconCode.set("-");
        commandedHeading.set(heading);
        manualGuidanceSelected = true;
    }

    public void setFlightPlanRoute(String routeList) {
        String firstRouteCode = firstRouteCode(routeList);
        if ("N/A".equals(firstRouteCode) || manualGuidanceSelected) {
            return;
        }

        targetBeaconCode.set(firstRouteCode);
        previousTargetBeaconCode.set("N/A");
        commandedHeading.set(Double.NaN);
    }

    private String firstRouteCode(String routeList) {
        if (routeList == null || routeList.isBlank()) {
            return "N/A";
        }
        String[] tokens = routeList.trim().split("\\s+");
        return tokens.length == 0 ? "N/A" : normalizedBeaconCode(tokens[0]);
    }

    private String normalizedBeaconCode(String code) {
        if (code == null || code.isBlank()) {
            return "N/A";
        }
        return code.trim().toUpperCase();
    }

    private double normalizedHeading(String headingText) {
        if (headingText == null || headingText.isBlank()) {
            return Double.NaN;
        }
        try {
            int heading = Integer.parseInt(headingText.trim());
            int normalized = heading % 360;
            return normalized < 0 ? normalized + 360 : normalized;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private boolean isKnownBeaconTarget(String code) {
        return code != null && !code.isBlank() && !"-".equals(code) && !"N/A".equals(code);
    }
}
