package com.motosales.config;

public final class AppConfig {
    private AppConfig() {
    }

    public static String baseUrl() {
        return get("APP_BASE_URL", "http://localhost:8080/motosales");
    }

    public static String googleClientId() {
        return get("GOOGLE_CLIENT_ID", "");
    }

    public static String googleClientSecret() {
        return get("GOOGLE_CLIENT_SECRET", "");
    }

    public static String mailHost() {
        return get("MAIL_HOST", "smtp.gmail.com");
    }

    public static int mailPort() {
        return Integer.parseInt(get("MAIL_PORT", "587"));
    }

    public static String mailUsername() {
        return get("MAIL_USERNAME", "");
    }

    public static String mailPassword() {
        return get("MAIL_PASSWORD", "");
    }

    public static String mailFrom() {
        return get("MAIL_FROM", mailUsername());
    }

    public static String vnpayTmnCode() {
        return get("VNPAY_TMN_CODE", "");
    }

    public static String vnpayHashSecret() {
        return get("VNPAY_HASH_SECRET", "");
    }

    public static String vnpayPayUrl() {
        return get("VNPAY_PAY_URL", "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
    }

    private static String get(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
