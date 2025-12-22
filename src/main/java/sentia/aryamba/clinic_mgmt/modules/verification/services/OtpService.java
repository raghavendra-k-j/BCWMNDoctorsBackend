package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Shared service for OTP generation and verification.
 * <p>
 * Used by password reset, identity verification, and other OTP-based flows.
 * Provides cryptographically secure OTP generation and constant-time verification.
 */
@Service
@RequiredArgsConstructor
public class OtpService {

    private final PasswordEncoder passwordEncoder;

    private static final int OTP_LENGTH = 6;

    /**
     * Generates a cryptographically secure 6-digit OTP.
     *
     * @return the generated OTP as a zero-padded 6-digit string
     */
    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int upperBound = (int) Math.pow(10, OTP_LENGTH);
        int num = random.nextInt(upperBound);
        return String.format("%0" + OTP_LENGTH + "d", num);
    }

    /**
     * Hashes an OTP for secure storage using BCrypt.
     *
     * @param plainOtp the plain text OTP
     * @return the hashed OTP
     */
    public String hashOtp(String plainOtp) {
        return passwordEncoder.encode(plainOtp);
    }

    /**
     * Verifies a plain OTP against a hashed OTP using constant-time comparison.
     * <p>
     * BCrypt's matches method provides protection against timing attacks.
     *
     * @param plainOtp  the plain text OTP entered by user
     * @param hashedOtp the hashed OTP stored in database
     * @return true if the OTPs match, false otherwise
     */
    public boolean verifyOtp(String plainOtp, String hashedOtp) {
        if (plainOtp == null || hashedOtp == null) {
            return false;
        }
        return passwordEncoder.matches(plainOtp, hashedOtp);
    }
}
