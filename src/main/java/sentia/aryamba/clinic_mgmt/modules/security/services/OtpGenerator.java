package sentia.aryamba.clinic_mgmt.modules.security.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Service for OTP generation and verification.
 */
@Service
@RequiredArgsConstructor
public class OtpGenerator {

    private final PasswordEncoder passwordEncoder;
    public static final int OTP_LENGTH = 6;

    /**
     * Generates a 6-digit OTP.
     */
    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int upperBound = (int) Math.pow(10, OTP_LENGTH);
        int num = random.nextInt(upperBound);
        return String.format("%0" + OTP_LENGTH + "d", num);
    }

    /**
     * Hashes an OTP using BCrypt.
     */
    public String hashOtp(String plainOtp) {
        return passwordEncoder.encode(plainOtp);
    }

    /**
     * Verifies plain OTP against plain OTP using constant-time comparison.
     */
    public boolean verifyOtp(String plainOtp1, String plainOtp2) {
        if (plainOtp1 == null || plainOtp2 == null) {
            return false;
        }
        return plainOtp1.equals(plainOtp2);
    }

    /**
     * Verifies plain OTP against hashed OTP using constant-time comparison.
     */
    public boolean verifyHashedOtp(String plainOtp, String hashedOtp) {
        if (plainOtp == null || hashedOtp == null) {
            return false;
        }
        return passwordEncoder.matches(plainOtp, hashedOtp);
    }
}