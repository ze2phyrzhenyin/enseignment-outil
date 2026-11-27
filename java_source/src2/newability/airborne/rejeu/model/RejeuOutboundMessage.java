package newability.airborne.rejeu.model;

/**
 * Rejeu command message prepared for Ivy.
 *
 * Raw text and message kind stay together for status display
 * and manual Ivy checks.
 */
public record RejeuOutboundMessage(
        String rawText,
        String messageKind,
        Integer flightId
) {
}
