package com.TravelBooking.servlet;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;

final class RegistrationChallenge implements Serializable {
    private static final long serialVersionUID = 1L;
    static final String SESSION_KEY = "registrationChallenge";
    static final long VALID_SECONDS = 10 * 60;
    static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    String fullName;
    String username;
    String phone;
    String email;
    String passwordHash;
    byte[] salt;
    byte[] otpHash;
    long createdAt;
    int attempts;

    static String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    static RegistrationChallenge create(String fullName, String username,
            String phone, String email, String passwordHash, String otp) {
        RegistrationChallenge value = new RegistrationChallenge();
        value.fullName = fullName;
        value.username = username;
        value.phone = phone;
        value.email = email;
        value.passwordHash = passwordHash;
        value.salt = new byte[24];
        RANDOM.nextBytes(value.salt);
        value.otpHash = hash(value.salt, otp);
        value.createdAt = Instant.now().getEpochSecond();
        return value;
    }

    boolean matches(String otp) {
        return MessageDigest.isEqual(otpHash, hash(salt, otp));
    }

    boolean isExpired() {
        return Instant.now().getEpochSecond() - createdAt > VALID_SECONDS;
    }

    void renew(String otp) {
        RANDOM.nextBytes(salt);
        otpHash = hash(salt, otp);
        createdAt = Instant.now().getEpochSecond();
        attempts = 0;
    }

    private static byte[] hash(byte[] salt, String otp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(otp.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
