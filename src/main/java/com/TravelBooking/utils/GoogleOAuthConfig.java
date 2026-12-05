package com.TravelBooking.utils;

public final class GoogleOAuthConfig {
    public static final String AUTH_ENDPOINT = "https://accounts.google.com/o/oauth2/v2/auth";
    public static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    public static final String USERINFO_ENDPOINT = "https://openidconnect.googleapis.com/v1/userinfo";

    private GoogleOAuthConfig() {
    }

    public static String clientId() {
        return setting("GOOGLE_CLIENT_ID", "google.client.id");
    }

    public static String clientSecret() {
        return setting("GOOGLE_CLIENT_SECRET", "google.client.secret");
    }

    public static boolean isConfigured() {
        return !clientId().isBlank() && !clientSecret().isBlank();
    }

    private static String setting(String environmentName, String propertyName) {
        String value = System.getenv(environmentName);
        if (value == null || value.isBlank()) {
            value = System.getProperty(propertyName);
        }
        return value == null ? "" : value.trim();
    }
}
