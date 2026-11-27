package newability.ground.ui.panel;

import fr.enac.sita.visuradar.model.Airspace;
import fr.enac.sita.visuradar.model.IBeacon;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import newability.ground.communication.CommunicationStatusModel;
import newability.ground.model.SelfTraffic;
import newability.ground.model.TargetBeaconModel;

/**
 * Read-only side panel for aircraft parameters and communication status.
 *
 * The panel binds directly to JavaFX properties, so each received Rejeu update
 * is shown without manual refresh code.
 */
public class FlightParametersView extends VBox {

    private static final double LABEL_COLUMN_WIDTH = 140.0;
    private static final double PANEL_WIDTH = 390.0;

    public FlightParametersView(
            SelfTraffic traffic,
            TargetBeaconModel targetBeacon,
            Airspace airspace,
            CommunicationStatusModel status) {
        setSpacing(10);
        setPadding(new Insets(12));
        setMinWidth(PANEL_WIDTH);
        setPrefWidth(PANEL_WIDTH);
        setMaxWidth(PANEL_WIDTH);
        getStyleClass().add("flight-parameters-panel");

        Label title = new Label("FLIGHT PARAMETERS");
        title.getStyleClass().add("flight-parameters-title");

        GridPane grid = createGrid();
        addSectionHeader(grid, 0, "COMMUNICATION", "/newability/ground/images/com logo.png");
        addTextRow(grid, 1, "Link status", status.connectionStatusProperty());
        addTextRow(grid, 2, "Command status", status.commandAvailabilityStatusProperty());
        addTextRow(grid, 3, "Recent order", status.recentOrderTextProperty());
        addTextRow(grid, 4, "Execution", status.commandExecutionStatusProperty());

        addSectionHeader(grid, 6, "AIRCRAFT STATUS", "/newability/ground/images/air logo.png");
        addTextRow(grid, 7, "Flight ID", traffic.flightIdProperty());
        addTextRow(grid, 8, "Call sign", traffic.callSignProperty());
        addNumberRow(grid, 9, "Speed", Bindings.format("%.0f kt", traffic.groundSpeedProperty()));
        addNumberRow(grid, 10, "Heading", Bindings.format("%.0f deg", traffic.headingProperty()));
        addNumberRow(grid, 11, "Flight Level", Bindings.format("FL %.0f", traffic.aflProperty()));

        addSectionHeader(grid, 13, "MISSION STATUS", "/newability/ground/images/miss logo.png");
        addTextRow(grid, 14, "Current target", currentTargetBinding(targetBeacon));
        addTextRow(grid, 15, "Estimated Time", estimatedTimeBinding(traffic, targetBeacon, airspace));

        getChildren().addAll(title, createScroller(grid));
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(LABEL_COLUMN_WIDTH);
        labelColumn.setPrefWidth(LABEL_COLUMN_WIDTH);

        ColumnConstraints valueColumn = new ColumnConstraints();
        valueColumn.setHgrow(Priority.ALWAYS);
        valueColumn.setFillWidth(true);

        grid.getColumnConstraints().addAll(labelColumn, valueColumn);
        return grid;
    }

    private ScrollPane createScroller(GridPane grid) {
        ScrollPane scroller = new ScrollPane(grid);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.getStyleClass().add("parameter-scroller");
        VBox.setVgrow(scroller, Priority.ALWAYS);
        return scroller;
    }

    private void addSectionHeader(GridPane grid, int row, String title, String iconPath) {
        HBox header = new HBox(8, icon(iconPath), sectionLabel(title));
        header.getStyleClass().add("parameter-section-header");
        grid.add(header, 0, row, 2, 1);
    }

    private ImageView icon(String iconPath) {
        ImageView imageView = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
        imageView.setFitWidth(20);
        imageView.setFitHeight(20);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("parameter-section-title");
        return label;
    }

    private void addTextRow(GridPane grid, int row, String name, javafx.beans.value.ObservableValue<String> value) {
        Label label = new Label(name);
        label.setMinWidth(Region.USE_PREF_SIZE);
        label.getStyleClass().add("parameter-label");
        Label data = new Label();
        data.textProperty().bind(value);
        data.setWrapText(true);
        data.setMaxWidth(Double.MAX_VALUE);
        data.getStyleClass().add("parameter-data");
        grid.add(label, 0, row);
        grid.add(data, 1, row);
        GridPane.setHgrow(data, Priority.ALWAYS);
    }

    private void addNumberRow(GridPane grid, int row, String name, javafx.beans.value.ObservableValue<String> value) {
        addTextRow(grid, row, name, value);
    }

    private StringBinding currentTargetBinding(TargetBeaconModel targetBeacon) {
        return Bindings.createStringBinding(
                () -> displayTargetText(targetBeacon.targetBeaconCode()),
                targetBeacon.targetBeaconCodeProperty());
    }

    private StringBinding estimatedTimeBinding(SelfTraffic traffic, TargetBeaconModel targetBeacon, Airspace airspace) {
        return Bindings.createStringBinding(
                () -> estimatedTimeText(traffic, targetBeacon, airspace),
                traffic.xProperty(),
                traffic.yProperty(),
                traffic.groundSpeedProperty(),
                targetBeacon.targetBeaconCodeProperty());
    }

    private String estimatedTimeText(SelfTraffic traffic, TargetBeaconModel targetBeacon, Airspace airspace) {
        String targetCode = targetBeacon.targetBeaconCode();
        if ("-".equals(targetCode)) {
            return "-";
        }

        IBeacon target = airspace.getBeaconsByNameMap().get(targetCode);
        double speed = traffic.groundSpeedProperty().get();
        if (target == null || speed <= 0.0) {
            return "N/A";
        }

        // Use the same map coordinates as the yellow target line: aircraft is
        // drawn at (x, -y), while published beacons already use map coordinates.
        double aircraftX = traffic.xProperty().get();
        double aircraftY = -traffic.yProperty().get();
        double distance = Math.hypot(target.getX() - aircraftX, target.getY() - aircraftY);
        double minutes = distance / speed * 60.0;
        return formatMinutes(minutes);
    }

    private String displayTargetText(String targetCode) {
        return "-".equals(targetCode) ? "-" : targetCode;
    }

    private String formatMinutes(double minutes) {
        if (Double.isNaN(minutes) || Double.isInfinite(minutes) || minutes < 0.0) {
            return "N/A";
        }

        int totalSeconds = (int) Math.round(minutes * 60.0);
        int wholeMinutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d min %02d sec", wholeMinutes, seconds);
    }
}
