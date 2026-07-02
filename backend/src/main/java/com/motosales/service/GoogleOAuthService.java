package com.motosales.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motosales.config.AppConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class GoogleOAuthService {
    private final ObjectMapper mapper = new ObjectMapper();

    public String authUrl(String state) {
        return "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + encode(AppConfig.googleClientId())
                + "&redirect_uri=" + encode(AppConfig.baseUrl() + "/auth/google/callback")
                + "&response_type=code"
                + "&scope=" + encode("openid email profile")
                + "&state=" + encode(state)
                + "&access_type=online";
    }

    public GoogleProfile fetchProfile(String code) throws IOException {
        String body = "code=" + encode(code)
                + "&client_id=" + encode(AppConfig.googleClientId())
                + "&client_secret=" + encode(AppConfig.googleClientSecret())
                + "&redirect_uri=" + encode(AppConfig.baseUrl() + "/auth/google/callback")
                + "&grant_type=authorization_code";
        HttpURLConnection tokenConnection = post("https://oauth2.googleapis.com/token", body);
        JsonNode tokenJson = mapper.readTree(tokenConnection.getInputStream());
        String accessToken = tokenJson.path("access_token").asText();

        HttpURLConnection userConnection = (HttpURLConnection) new URL("https://www.googleapis.com/oauth2/v3/userinfo").openConnection();
        userConnection.setRequestProperty("Authorization", "Bearer " + accessToken);
        JsonNode profileJson = mapper.readTree(userConnection.getInputStream());
        return new GoogleProfile(
                profileJson.path("sub").asText(),
                profileJson.path("name").asText(),
                profileJson.path("email").asText(),
                profileJson.path("email_verified").asBoolean(false)
        );
    }

    private HttpURLConnection post(String url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return connection;
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, "UTF-8");
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static class GoogleProfile {
        private final String id;
        private final String name;
        private final String email;
        private final boolean emailVerified;

        public GoogleProfile(String id, String name, String email, boolean emailVerified) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.emailVerified = emailVerified;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public boolean isEmailVerified() {
            return emailVerified;
        }
    }
}
