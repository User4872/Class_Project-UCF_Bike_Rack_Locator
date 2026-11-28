package com.example.campus_bike_rack_locator;

import java.util.Locale;

/**
 * Sign-up / login input rules, kept free of Android and Firebase code
 */
public final class InputValidator {

    public static final String EMAIL_DOMAIN = "@bikerack.example";
    public static final int MIN_PASSWORD_LENGTH = 6; // Firebase Auth's minimum

    private InputValidator() { }

    /** Trims and lower-cases, so "  JDoe " and "jdoe" are the same account. Null becomes "". */
    public static String cleanUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.US);
    }

    /** Expects an already-cleaned username: 3-20 characters of a-z, 0-9, dot, underscore. */
    public static boolean isValidUsername(String cleanedUsername) {
        return cleanedUsername != null && cleanedUsername.matches("[a-z0-9._]{3,20}");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /** The hidden Firebase Auth email for a username (cleans it first). */
    public static String toEmail(String username) {
        return cleanUsername(username) + EMAIL_DOMAIN;
    }
}