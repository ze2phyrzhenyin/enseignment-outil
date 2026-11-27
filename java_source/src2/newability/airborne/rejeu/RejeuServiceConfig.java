package newability.airborne.rejeu;

/**
 * Startup configuration for Ivy and Rejeu filtering.
 *
 * Host, domain, and flight id are grouped here because they changed often during tests.
 */
public record RejeuServiceConfig(
        int boundFlightId,
        String ivyDomain,
        String appName
) {
    public RejeuServiceConfig {
        ivyDomain = (ivyDomain == null || ivyDomain.isBlank()) ? "224.255.255.255:2010" : ivyDomain;
        appName = (appName == null || appName.isBlank()) ? "AirborneCodec" : appName;
    }
}
