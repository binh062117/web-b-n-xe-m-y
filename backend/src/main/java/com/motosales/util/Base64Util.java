package com.motosales.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class Base64Util {
    private Base64Util() {
    }

    public static String encodeBytes(byte[] value) {
        if (value == null || value.length == 0) {
            return null;
        }
        return Base64.getEncoder().encodeToString(value);
    }

    public static String encodeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodeText(String encoded) {
        if (encoded == null || encoded.trim().isEmpty()) {
            return null;
        }
        return new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
    }

    public static boolean looksLikeBase64(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        try {
            Base64.getDecoder().decode(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
