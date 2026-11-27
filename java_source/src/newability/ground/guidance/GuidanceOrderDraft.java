package newability.ground.guidance;

import newability.ground.communication.UplinkOrder;

/**
 * One user-entered order while it moves through the order state machine.
 */
public record GuidanceOrderDraft(
        String displayName,
        UplinkOrder order,
        String summary,
        String validationError
) {

    public boolean isValid() {
        return validationError == null || validationError.isBlank();
    }
}
