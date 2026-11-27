package newability.ground.guidance;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Window;
import newability.ground.communication.UplinkOrder;

import java.util.Map;
import java.util.function.Function;

/**
 * Small reusable view for one guidance order widget.
 */
public class GuidanceOrderView extends VBox {

    private final String title;
    private final String commandKind;
    private final String fieldKey;
    private final ValueValidator validator;
    private final Function<String, String> valueNormalizer;
    private final Function<String, String> displayFormatter;
    private final GuidanceOrder guidanceOrder;
    private final TextField input = new TextField();

    public GuidanceOrderView(
            String title,
            String commandKind,
            String fieldKey,
            String fieldLabel,
            String constraint,
            String prompt,
            ValueValidator validator,
            Function<String, String> valueNormalizer,
            Function<String, String> displayFormatter,
            GuidanceOrder.OrderSender sender) {
        super(6);
        this.title = title;
        this.commandKind = commandKind;
        this.fieldKey = fieldKey;
        this.validator = validator;
        this.valueNormalizer = valueNormalizer;
        this.displayFormatter = displayFormatter;
        this.guidanceOrder = (GuidanceOrder) new GuidanceOrder(this, sender).activate();

        input.setPromptText(prompt);
        input.setMaxWidth(Double.MAX_VALUE);
        input.getStyleClass().add("guidance-input");

        Button send = new Button("Send");
        send.setGraphic(icon("/newability/ground/images/send.png", 18));
        send.setMaxWidth(Double.MAX_VALUE);
        send.getStyleClass().add("send-button");
        send.setOnAction(event -> submitOrder());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        setPadding(new Insets(10));
        setMinWidth(130);
        setPrefWidth(210);
        setMaxWidth(Double.MAX_VALUE);
        setMinHeight(140);
        getStyleClass().add("guidance-order");

        getChildren().addAll(
                panelTitleRow(title),
                fieldLabel(fieldLabel),
                constraintLabel(constraint),
                input,
                spacer,
                send);
    }

    public GuidanceOrder guidanceOrder() {
        return guidanceOrder;
    }

    public void showInvalid(GuidanceOrderDraft draft, Runnable okAction) {
        String error = draft == null ? "Invalid order." : draft.validationError();
        Alert alert = new Alert(Alert.AlertType.ERROR, error, new ButtonType("OK"));
        alert.setTitle("Invalid order");
        alert.setHeaderText(draft == null ? title : draft.displayName());
        showNonBlocking(alert, () -> {
            input.requestFocus();
            okAction.run();
        });
    }

    public void showConfirmation(GuidanceOrderDraft draft, Runnable yesAction, Runnable changeAction) {
        ButtonType yes = new ButtonType("Yes");
        ButtonType change = new ButtonType("Change");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, draft.summary(), yes, change);
        alert.setTitle("Confirm order");
        alert.setHeaderText(draft.displayName());
        showNonBlocking(alert, () -> {
            ButtonType button = alert.getResult();
            if (button == yes) {
                yesAction.run();
            } else {
                input.requestFocus();
                changeAction.run();
            }
        });
    }

    public void showTimeout(GuidanceOrderDraft draft, String message, Runnable okAction) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, new ButtonType("OK"));
        alert.setTitle("Timeout");
        alert.setHeaderText(draft == null ? title : draft.displayName());
        showNonBlocking(alert, okAction);
    }

    private void showNonBlocking(Alert alert, Runnable hiddenAction) {
        Window owner = getScene() == null ? null : getScene().getWindow();
        if (owner != null) {
            alert.initOwner(owner);
            alert.initModality(Modality.WINDOW_MODAL);
        }
        alert.setOnHidden(event -> {
            if (hiddenAction != null) {
                Platform.runLater(hiddenAction);
            }
        });
        alert.show();
    }

    private void submitOrder() {
        String value = input.getText() == null ? "" : input.getText().trim();
        String error = validator.validate(value);
        String normalizedValue = valueNormalizer.apply(value);
        GuidanceOrderDraft draft = new GuidanceOrderDraft(
                title,
                new UplinkOrder(commandKind, Map.of(fieldKey, normalizedValue)),
                title + " " + displayFormatter.apply(value),
                error);

        guidanceOrder.handleEvent(new GuidanceEvents.InputOrder(draft));
        guidanceOrder.handleEvent(new GuidanceEvents.ClickEnter());
    }

    private HBox panelTitleRow(String text) {
        HBox row = new HBox(8);
        String iconPath = orderIconPath(text);
        if (iconPath != null) {
            ImageView titleIcon = icon(iconPath, 24);
            if ("SPEED".equals(text)) {
                titleIcon.setTranslateY(0);
            }
            row.getChildren().add(titleIcon);
        }
        row.getChildren().add(panelTitle(text));
        row.getStyleClass().add("guidance-title-row");
        return row;
    }

    private ImageView icon(String iconPath, double size) {
        ImageView imageView = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    private String orderIconPath(String text) {
        if ("DIRECT TO".equals(text)) {
            return "/newability/ground/images/direct.png";
        }
        if ("HEADING".equals(text)) {
            return "/newability/ground/images/heading.png";
        }
        if ("SPEED".equals(text)) {
            return "/newability/ground/images/speed.png";
        }
        if ("FLIGHT LEVEL".equals(text)) {
            return "/newability/ground/images/flevel.png";
        }
        return null;
    }

    private Label panelTitle(String text) {
        Label label = new Label(text);
        label.setMinHeight(Region.USE_PREF_SIZE);
        label.getStyleClass().add("guidance-title");
        return label;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("guidance-field-label");
        return label;
    }

    private Label constraintLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.getStyleClass().add("guidance-constraint");
        return label;
    }

    @FunctionalInterface
    public interface ValueValidator {
        String validate(String value);
    }
}
