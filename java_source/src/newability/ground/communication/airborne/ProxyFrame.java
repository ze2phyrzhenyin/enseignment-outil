package newability.ground.communication.airborne;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parsed representation of one line received from the Airborne proxy.
 *
 * Frames follow the format NAME|key=value|key=value. Field values are decoded
 * here so the rest of the communication code can work with plain text.
 */
record ProxyFrame(String name, Map<String, String> fields) {

    static ProxyFrame parse(String line) {
        String[] tokens = line.split("\\|");
        if (tokens.length == 0 || tokens[0].isBlank()) {
            throw new IllegalArgumentException("empty proxy frame");
        }

        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i];
            int separator = token.indexOf('=');
            if (separator <= 0) {
                fields.put("message", decode(token));
            } else {
                fields.put(token.substring(0, separator), decode(token.substring(separator + 1)));
            }
        }
        return new ProxyFrame(tokens[0], fields);
    }

    static String encode(String value) {
        return value == null ? "" : URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
