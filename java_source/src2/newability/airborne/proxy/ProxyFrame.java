package newability.airborne.proxy;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public record ProxyFrame(String name, Map<String, String> fields) {

    public static String line(String name, Object... keyAndValuePairs) {
        StringBuilder line = new StringBuilder(name);
        for (int i = 0; i < keyAndValuePairs.length - 1; i += 2) {
            appendField(line, String.valueOf(keyAndValuePairs[i]), keyAndValuePairs[i + 1]);
        }
        return line.toString();
    }

    static ProxyFrame parse(String line) {
        String[] tokens = line.split("\\|");
        if (tokens.length == 0 || tokens[0].isBlank()) {
            throw new IllegalArgumentException("Empty proxy frame.");
        }

        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i];
            int separator = token.indexOf('=');
            if (separator <= 0) {
                throw new IllegalArgumentException("Bad proxy field: " + token);
            }
            fields.put(token.substring(0, separator), decode(token.substring(separator + 1)));
        }
        return new ProxyFrame(tokens[0], fields);
    }

    static String encode(String value) {
        return value == null ? "" : URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static void appendField(StringBuilder line, String key, Object value) {
        if (value == null) {
            return;
        }
        String text = String.valueOf(value);
        if (!text.isBlank()) {
            line.append('|').append(key).append('=').append(encode(text));
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
