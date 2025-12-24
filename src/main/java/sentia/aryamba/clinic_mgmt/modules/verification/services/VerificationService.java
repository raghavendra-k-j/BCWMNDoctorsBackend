package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.exceptions.VerificationFailedException;
import sentia.aryamba.clinic_mgmt.modules.verification.exceptions.VerificationRateLimitException;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Service for handling verification (OTP) operations.
 * <p>
 * Provides functionality to initiate verification by generating and sending OTPs,
 * and to verify submitted codes. Implements security best practices including:
 * <ul>
 *     <li>OTP hashing before storage</li>
 *     <li>Constant-time code comparison (via PasswordEncoder)</li>
 *     <li>Rate limiting by IP and identifier</li>
 *     <li>Max verification attempts enforcement</li>
 *     <li>Status validation to prevent reuse</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class VerificationService {

    private final VerificationRepo verificationRepo;
    private final VerificationSenderService senderService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Initiates a new verification flow by generating and sending an OTP.
     * <p>
     * This method:
     * <ol>
     *     <li>Checks rate limits for the IP and identifier</li>
     *     <li>Invalidates any previous pending verifications for the same intent</li>
     *     <li>Generates a cryptographically secure OTP</li>
     *     <li>Stores the hashed OTP in the database</li>
     *     <li>Sends the plain OTP to the user after transaction commit</li>
     * </ol>
     *
     * @param req the verification initiation request containing all required parameters
     * @return response containing the verification ID for subsequent verification calls
     * @throws VerificationRateLimitException if rate limits are exceeded
     */
    @Transactional
    public InitiateVerificationRes initiateVerification(@NotNull @Valid InitiateVerificationReq req) {
        String identifier = req.getIdentifier();
        IdentifierType identifierType = req.getIdentifierType();

        // Rate limiting check
        checkRateLimit(identifier, req.getIpAddress(), req.getRateLimitWindowMinutes(), req.getMaxAttempts());

        // Invalidate previous pending codes for same intent
        if (identifierType == IdentifierType.EMAIL) {
            verificationRepo.updateStatusForPendingVerificationsByEmail(
                    req.getEmail(),
                    req.getVerificationIntent(),
                    VerificationStatus.PENDING,
                    VerificationStatus.EXPIRED
            );
        } else {
            verificationRepo.updateStatusForPendingVerificationsByPhone(
                    req.getPhone(),
                    req.getVerificationIntent(),
                    VerificationStatus.PENDING,
                    VerificationStatus.EXPIRED
            );
        }

        // Generate OTP (plain text for sending)
        String plainOtp = generateOtp(req.getOtpLength());

        // Hash OTP for secure storage
        String hashedOtp = passwordEncoder.encode(plainOtp);

        // Save Entity with hashed code
        VerificationEntity entity = new VerificationEntity();
        entity.setFacilityId(req.getFacilityId());
        entity.setEmail(req.getEmail());
        entity.setPhone(req.getPhone());
        entity.setPhoneOtpChannel(req.getPhoneOtpChannel());
        entity.setVerificationIntent(req.getVerificationIntent());
        entity.setCode(hashedOtp);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(req.getExpiryMinutes()));
        entity.setStatus(VerificationStatus.PENDING);
        entity.setIpAddress(req.getIpAddress());
        entity.setUserAgent(req.getUserAgent());

        verificationRepo.save(entity);

        // Capture values for async callback (need plain OTP for sending)
        final int expiryMinutes = req.getExpiryMinutes();

        // Send Message after transaction commit (with plain OTP, not hashed)
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // Create a temporary entity copy with plain OTP for sending
                VerificationEntity sendEntity = new VerificationEntity();
                sendEntity.setPhoneOtpChannel(entity.getPhoneOtpChannel());
                sendEntity.setEmail(entity.getEmail());
                sendEntity.setPhone(entity.getPhone());
                sendEntity.setCode(plainOtp); // Use plain OTP for sending
                senderService.sendMessage(sendEntity, expiryMinutes);
            }
        });

        InitiateVerificationRes res = new InitiateVerificationRes();
        res.setVerificationId(entity.getVerificationId());
        return res;
    }

    /**
     * Verifies a submitted OTP code against a pending verification.
     * <p>
     * This method performs the following validations:
     * <ol>
     *     <li>Verifies the session exists</li>
     *     <li>Checks the verification is still in PENDING status</li>
     *     <li>Checks if max attempts have been exceeded</li>
     *     <li>Checks if the code has expired</li>
     *     <li>Validates the code using constant-time comparison</li>
     * </ol>
     *
     * @param req the verification request containing facility ID, verification ID, and code
     * @return response indicating success with the verification ID
     * @throws VerificationFailedException if verification fails for any reason
     */
    @Transactional
    public VerifyCodeRes verify(@Valid VerifyCodeReq req) {
        // Fetch entity
        VerificationEntity entity = verificationRepo.findByFacilityIdAndVerificationId(
                req.getFacilityId(),
                req.getVerificationId()
        ).orElseThrow(() -> new VerificationFailedException(
                "Verification session not found.",
                VerificationFailedException.Reason.VERIFICATION_NOT_FOUND
        ));

        // Status check - must be PENDING
        if (entity.getStatus() == VerificationStatus.VERIFIED) {
            throw new VerificationFailedException(
                    "Verification already completed.",
                    VerificationFailedException.Reason.ALREADY_VERIFIED
            );
        }

        if (entity.getStatus() != VerificationStatus.PENDING) {
            throw new VerificationFailedException(
                    "Verification session is no longer valid.",
                    VerificationFailedException.Reason.EXPIRED_CODE
            );
        }

        // Max attempts check - BEFORE incrementing (use maxAttempts from request)
        int maxAttempts = req.getMaxAttempts();
        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(VerificationStatus.FAILED);
            verificationRepo.save(entity);
            throw new VerificationFailedException(
                    "Maximum verification attempts exceeded.",
                    VerificationFailedException.Reason.MAX_ATTEMPTS_EXCEEDED
            );
        }

        // Expired check
        if (entity.isExpired()) {
            entity.setStatus(VerificationStatus.EXPIRED);
            verificationRepo.save(entity);
            throw new VerificationFailedException(
                    "Verification code expired.",
                    VerificationFailedException.Reason.EXPIRED_CODE
            );
        }

        // Code match check using constant-time comparison (via PasswordEncoder)
        if (passwordEncoder.matches(req.getCode(), entity.getCode())) {
            entity.setStatus(VerificationStatus.VERIFIED);
            verificationRepo.save(entity);

            VerifyCodeRes res = new VerifyCodeRes();
            res.setVerificationId(entity.getVerificationId());
            res.setSuccess(true);
            return res;
        }

        // Increment attempts on failure
        entity.setAttempts(entity.getAttempts() + 1);

        // Check if this attempt caused max attempts to be exceeded
        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(VerificationStatus.FAILED);
            verificationRepo.save(entity);
            throw new VerificationFailedException(
                    "Maximum verification attempts exceeded.",
                    VerificationFailedException.Reason.MAX_ATTEMPTS_EXCEEDED
            );
        }

        verificationRepo.save(entity);
        throw new VerificationFailedException(
                "Invalid verification code.",
                VerificationFailedException.Reason.INVALID_CODE
        );
    }

    /**
     * Generates a cryptographically secure OTP of the specified length.
     *
     * @param length the number of digits in the OTP (4-6)
     * @return the generated OTP as a zero-padded string
     */
    private String generateOtp(int length) {
        SecureRandom random = new SecureRandom();
        int upperBound = (int) Math.pow(10, length);
        int num = random.nextInt(upperBound);
        return String.format("%0" + length + "d", num);
    }

    /**
     * Checks rate limits for verification requests.
     * <p>
     * Enforces limits on both IP address and identifier to prevent:
     * <ul>
     *     <li>Brute force attacks from a single IP</li>
     *     <li>OTP spam targeting a single user</li>
     * </ul>
     *
     * @param identifier       the email or phone being verified
     * @param ipAddress        the client's IP address
     * @param windowInMinutes  the time window for counting attempts
     * @param maxAttempts      the maximum allowed attempts within the window
     * @throws VerificationRateLimitException if either limit is exceeded
     */
    private void checkRateLimit(String identifier, String ipAddress, int windowInMinutes, int maxAttempts) {
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(windowInMinutes);

        long ipCount = verificationRepo.countAttemptsByIp(ipAddress, windowStart);
        if (ipCount >= maxAttempts) {
            throw new VerificationRateLimitException(
                    "Rate limit exceeded for IP. Please try again later.",
                    VerificationRateLimitException.RateLimitType.IP_ADDRESS,
                    ipAddress,
                    identifier,
                    windowInMinutes,
                    maxAttempts
            );
        }

        long idCount = verificationRepo.countAttemptsByEmailOrPhone(identifier, windowStart);
        if (idCount >= maxAttempts) {
            throw new VerificationRateLimitException(
                    "Rate limit exceeded for this account. Please try again later.",
                    VerificationRateLimitException.RateLimitType.IDENTIFIER,
                    ipAddress,
                    identifier,
                    windowInMinutes,
                    maxAttempts
            );
        }
    }
}
