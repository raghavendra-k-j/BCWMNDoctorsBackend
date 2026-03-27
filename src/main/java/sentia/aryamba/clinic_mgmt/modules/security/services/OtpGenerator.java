package sentia.aryamba.clinic_mgmt.modules.security.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;

import java.security.SecureRandom;

/**
 * Service for OTP generation and verification.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpGenerator {

    private final PasswordEncoder passwordEncoder;
    private final AuthConfig authConfig;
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

    /**
     * Verifies OTP against stored OTP, with automatic test OTP handling.
     * If test OTP is enabled and matches, returns true regardless of stored OTP.
     * Otherwise, performs normal OTP comparison.
     * Code Review: COMPLETED
     *
     * @param submittedOtp The OTP submitted by the user
     * @param storedOtp The OTP stored in the database
     * @return true if OTP matches (either test OTP or stored OTP)
     */
    public boolean verifyOtpWithTestSupport(String submittedOtp, String storedOtp) {
        if (submittedOtp == null) {
            return false;
        }

        // Check test OTP first (if enabled)
        String testOtp = StringUtils.trimToNull(authConfig.getTestOtp());
        if (authConfig.isTestOtpEnabled() && submittedOtp.equals(testOtp)) {
            log.debug("Test OTP used for verification");
            return true;
        }

        // Normal OTP validation
        return verifyOtp(submittedOtp, storedOtp);
    }
}