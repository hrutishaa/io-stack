package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.core.BadRequestException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Attributes {

    static final int MAX_ENCODED = 2000;

    private Attributes() {
    }

    public static String encode(Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return "";
        }
        StringBuilder encoded = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : attributes.entrySet()) {
            if (!first) {
                encoded.append('&');
            }
            first = false;
            encoded.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            encoded.append('=');
            encoded.append(URLEncoder.encode(entry.getValue() == null ? "" : entry.getValue(), StandardCharsets.UTF_8));
        }
        if (encoded.length() > MAX_ENCODED) {
            throw new BadRequestException("attributes exceed " + MAX_ENCODED + " characters");
        }
        return encoded.toString();
    }

    public static Map<String, String> decode(String raw) {
        if (raw == null || raw.isBlank()) {
            return Map.of();
        }
        Map<String, String> attributes = new LinkedHashMap<>();
        for (String pair : raw.split("&")) {
            int separator = pair.indexOf('=');
            if (separator < 0) {
                continue;
            }
            String key = URLDecoder.decode(pair.substring(0, separator), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8);
            attributes.put(key, value);
        }
        return Map.copyOf(attributes);
    }
}
