package newability.ground.guidance;

/**
 * Events used by the order send/receive state machine.
 */
public final class GuidanceEvents {

    private GuidanceEvents() {
    }

    public record InputOrder(GuidanceOrderDraft draft) {
    }

    public record ClickEnter() {
    }

    public record ClickOk() {
    }

    public record ClickChange() {
    }

    public record ClickYes() {
    }

    public record Timeout(String message) {
    }

    public record AckReceived(String message) {
    }
}
