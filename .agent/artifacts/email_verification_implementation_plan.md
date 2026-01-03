# Email Verification Implementation Plan

## Executive Summary

This plan outlines the comprehensive refactoring of the email verification system to implement:
1. **Three Core Public Methods**: `initiateVerification()`, `resendOtp()`, `verifyOtp()`
2. **Exponential Backoff Timing** for OTP resend with configurable attempts
3. **User ID-Based Rate Limiting** (reliable, no IP/user-agent dependency)
4. **Async Email Sending** (separate thread after transaction commit)
5. **Professional Error Messages** (i18n-based, user-friendly)

---

## Current State Analysis

### Issues Identified in Existing Code

1. **Hardcoded Values**:
   - Fixed 30-second resend interval (`LocalDateTime.now().plusSeconds(30)`)
   - Uses non-existent `idaConfigurationHelper` (should be `idaConfigHelper`)
   - No backoff timing logic

2. **Missing Rate Limiting**:
   - `rateLimitInitRequest()` is a stub with `// TODO`
   - No user-based rate limiting implementation

3. **No Resend Attempt Tracking**:
   - OTP count per verification not enforced
   - No maximum resend limit

4. **No Max Verification Attempts Per OTP**:
   - `attempts` field exists but not enforced against a max

5. **Email Sending in Same Thread**:
   - Uses `TransactionSynchronization.afterCommit()` but not async
   - Can block response if email sending is slow

6. **Incomplete Validation**:
   - User ownership of verification not checked in resend/verify
   - Missing OTP attempt exhaustion handling

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     EmailVerificationService                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                  │
│  │  initiate()  │  │  resendOtp() │  │  verifyOtp() │                  │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘                  │
│         │                 │                 │                           │
│         ▼                 ▼                 ▼                           │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │          EmailVerificationRateLimitService (NEW)                │   │
│  │  • checkInitiateRateLimit(userId, intent)                       │   │
│  │  • checkResendRateLimit(verificationId, otpCount)               │   │
│  │  • calculateNextResendDelay(otpCount) → Backoff Logic           │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│         │                 │                 │                           │
│         ▼                 ▼                 ▼                           │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │           EmailVerificationConfigHelper (NEW)                   │   │
│  │  • getMaxOtpsPerVerification()                                  │   │
│  │  • getOtpExpiryMinutes()                                        │   │
│  │  • getSessionExpiryMinutes()                                    │   │
│  │  • getMaxVerifyAttemptsPerOtp()                                 │   │
│  │  • getBackoffConfig() → fixed intervals + exponential backoff   │   │
│  │  • getRateLimitConfig() → max verifications per user per window │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│         │                                                               │
│         ▼                                                               │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │              EmailOtpDeliveryService (NEW - @Async)             │   │
│  │  • sendOtpEmailAsync(verificationId, otpId)                     │   │
│  │  • Updates OtpEntity.deliveryStatus after send                  │   │
│  └─────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Detailed Implementation Plan

### Phase 1: Configuration Infrastructure

#### 1.1 Add New Configuration Keys to `IDAKeys.java`

```java
//#region Email Verification Configuration
public static final String EMAIL_VERIFICATION_SESSION_EXPIRY_MINUTES = "email-verification.session-expiry-minutes";
public static final String EMAIL_VERIFICATION_OTP_EXPIRY_MINUTES = "email-verification.otp-expiry-minutes";
public static final String EMAIL_VERIFICATION_MAX_OTPS_PER_SESSION = "email-verification.max-otps-per-session";
public static final String EMAIL_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP = "email-verification.max-verify-attempts-per-otp";

// Rate Limiting (User ID based)
public static final String EMAIL_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES = "email-verification.rate-limit.window-minutes";
public static final String EMAIL_VERIFICATION_RATE_LIMIT_MAX_REQUESTS = "email-verification.rate-limit.max-requests";

// Backoff Configuration
public static final String EMAIL_VERIFICATION_BACKOFF_FIXED_ATTEMPTS = "email-verification.backoff.fixed-attempts";
public static final String EMAIL_VERIFICATION_BACKOFF_FIXED_INTERVAL_SECONDS = "email-verification.backoff.fixed-interval-seconds";
public static final String EMAIL_VERIFICATION_BACKOFF_EXPONENTIAL_BASE_SECONDS = "email-verification.backoff.exponential-base-seconds";
public static final String EMAIL_VERIFICATION_BACKOFF_EXPONENTIAL_MAX_SECONDS = "email-verification.backoff.exponential-max-seconds";
//#endregion
```

#### 1.2 Add Configuration Helper Methods to `IDAConfigHelper.java`

```java
//#region Email Verification Configurations
public int getEmailVerificationSessionExpiryMinutes(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_SESSION_EXPIRY_MINUTES, 30);
}

public int getEmailVerificationOtpExpiryMinutes(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_OTP_EXPIRY_MINUTES, 10);
}

public int getEmailVerificationMaxOtpsPerSession(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_MAX_OTPS_PER_SESSION, 10);
}

public int getEmailVerificationMaxVerifyAttemptsPerOtp(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_MAX_VERIFY_ATTEMPTS_PER_OTP, 3);
}

public int getEmailVerificationRateLimitWindowMinutes(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_RATE_LIMIT_WINDOW_MINUTES, 60);
}

public int getEmailVerificationRateLimitMaxRequests(Long facilityId) {
    return configService.getIntegerValue(facilityId, IDAKeys.EMAIL_VERIFICATION_RATE_LIMIT_MAX_REQUESTS, 10);
}

public EmailVerificationBackoffConfig getEmailVerificationBackoffConfig(Long facilityId) {
    int fixedAttempts = configService.getIntegerValue(facilityId, 
        IDAKeys.EMAIL_VERIFICATION_BACKOFF_FIXED_ATTEMPTS, 3);
    int fixedIntervalSeconds = configService.getIntegerValue(facilityId, 
        IDAKeys.EMAIL_VERIFICATION_BACKOFF_FIXED_INTERVAL_SECONDS, 30);
    int exponentialBaseSeconds = configService.getIntegerValue(facilityId, 
        IDAKeys.EMAIL_VERIFICATION_BACKOFF_EXPONENTIAL_BASE_SECONDS, 60);
    int exponentialMaxSeconds = configService.getIntegerValue(facilityId, 
        IDAKeys.EMAIL_VERIFICATION_BACKOFF_EXPONENTIAL_MAX_SECONDS, 86400); // 24 hours
    
    return new EmailVerificationBackoffConfig(
        fixedAttempts, 
        fixedIntervalSeconds, 
        exponentialBaseSeconds, 
        exponentialMaxSeconds
    );
}
//#endregion
```

---

### Phase 2: New Model Classes

#### 2.1 Create `EmailVerificationBackoffConfig.java`

**Location**: `modules/verification/models/EmailVerificationBackoffConfig.java`

```java
package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Configuration for OTP resend backoff timing.
 * 
 * Backoff Behavior:
 * - First N attempts (fixedAttempts): Fixed interval (e.g., 30 seconds)
 * - Subsequent attempts: Exponential backoff starting from exponentialBaseSeconds
 *   - Attempt N+1: baseSeconds * 2^0 = baseSeconds
 *   - Attempt N+2: baseSeconds * 2^1 = baseSeconds * 2
 *   - Attempt N+3: baseSeconds * 2^2 = baseSeconds * 4
 *   - ... up to exponentialMaxSeconds (e.g., 24 hours)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationBackoffConfig {
    
    /**
     * Number of initial attempts with fixed interval (default: 3)
     */
    private int fixedAttempts;
    
    /**
     * Fixed interval in seconds for first N attempts (default: 30)
     */
    private int fixedIntervalSeconds;
    
    /**
     * Base interval in seconds for exponential backoff (default: 60)
     */
    private int exponentialBaseSeconds;
    
    /**
     * Maximum interval in seconds for exponential backoff (default: 86400 = 24 hours)
     */
    private int exponentialMaxSeconds;
}
```

#### 2.2 Update Response Models

**Update `EmailVerificationInitRes.java`**:
```java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationInitRes {
    private String actionId;
    private String maskedEmail;           // e.g., "j***n@example.com"
    private LocalDateTime expiresAt;
    private LocalDateTime nextResendAt;
    private int resendAttemptNumber;      // Current: 1 (first OTP sent)
    private int maxResendAttempts;        // e.g., 10
    private String message;               // User-friendly success message
}
```

**Update `EmailOtpResendRes.java`**:
```java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailOtpResendRes {
    private String actionId;
    private LocalDateTime nextResendAt;
    private int resendAttemptNumber;      // Current OTP number (2, 3, 4...)
    private int maxResendAttempts;        // e.g., 10
    private int remainingResends;         // How many more resends allowed
    private String message;               // User-friendly message
}
```

**Update `EmailOtpVerifyRes.java`**:
```java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailOtpVerifyRes {
    private String actionId;
    private boolean success;
    private int remainingAttempts;        // If failed, how many attempts left
    private String message;               // User-friendly message
}
```

---

### Phase 3: Rate Limiting Service

#### 3.1 Create `EmailVerificationRateLimitService.java`

**Location**: `modules/verification/services/EmailVerificationRateLimitService.java`

```java
package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.EmailVerificationBackoffConfig;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;

/**
 * Handles rate limiting and backoff timing for email verification.
 * 
 * Rate Limiting Strategy:
 * - Based on User ID (staff_id or patient_id) + Intent
 * - Tracks verification initiations within a sliding window
 * - Prevents abuse while allowing legitimate retries
 * 
 * Backoff Timing Strategy:
 * - First 3 OTPs: 30-second fixed interval
 * - OTPs 4-10: Exponential backoff (60s, 120s, 240s... up to 24 hours)
 */
@Service
@RequiredArgsConstructor
public class EmailVerificationRateLimitService {

    private final AppMessageSource ms;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;

    /**
     * Check if user can initiate a new verification.
     * Throws HttpException if rate limit exceeded.
     */
    public void checkInitiateRateLimit(Long facilityId, UserType userType, Long userId, VerificationIntent intent) {
        int windowMinutes = idaConfigHelper.getEmailVerificationRateLimitWindowMinutes(facilityId);
        int maxRequests = idaConfigHelper.getEmailVerificationRateLimitMaxRequests(facilityId);
        
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(windowMinutes);
        
        long currentCount = verificationRepo.countByUserAndIntentSince(
            userType.isStaff() ? userId : null,
            userType.isPatient() ? userId : null,
            intent,
            windowStart
        );
        
        if (currentCount >= maxRequests) {
            throw HttpException.fromError(
                ms.get(MIdentityAccess.email_verification_init_failed_title),
                HttpError.tooManyRequests(
                    ms.get(MIdentityAccess.email_verification_rate_limit_exceeded_detail, windowMinutes)
                )
            );
        }
    }

    /**
     * Check if user can resend OTP for a verification.
     * Validates:
     * 1. Max OTPs per session not exceeded
     * 2. Backoff timing respected
     * 
     * @return seconds until next resend is allowed (0 if allowed now)
     */
    public ResendCheckResult checkResendAllowed(Long facilityId, Long verificationId, long currentOtpCount, LocalDateTime lastOtpCreatedAt) {
        int maxOtps = idaConfigHelper.getEmailVerificationMaxOtpsPerSession(facilityId);
        
        // Check max OTPs limit
        if (currentOtpCount >= maxOtps) {
            return ResendCheckResult.maxAttemptsExceeded(maxOtps);
        }
        
        // Calculate backoff delay
        EmailVerificationBackoffConfig backoffConfig = idaConfigHelper.getEmailVerificationBackoffConfig(facilityId);
        long nextResendDelaySeconds = calculateNextResendDelay((int) currentOtpCount, backoffConfig);
        LocalDateTime nextResendAt = lastOtpCreatedAt.plusSeconds(nextResendDelaySeconds);
        
        if (LocalDateTime.now().isBefore(nextResendAt)) {
            return ResendCheckResult.mustWait(nextResendAt, (int) currentOtpCount, maxOtps);
        }
        
        return ResendCheckResult.allowed((int) currentOtpCount + 1, maxOtps, 
            calculateNextResendDelay((int) currentOtpCount + 1, backoffConfig));
    }

    /**
     * Calculate the delay in seconds before the next resend is allowed.
     * 
     * Algorithm:
     * - OTP 1-3 (otpCount 1-3): Fixed 30 seconds
     * - OTP 4+ (otpCount 4+): Exponential backoff
     *   - OTP 4: 60 seconds (base)
     *   - OTP 5: 120 seconds (base * 2)
     *   - OTP 6: 240 seconds (base * 4)
     *   - OTP 7: 480 seconds (base * 8)
     *   - ... capped at 24 hours
     */
    public long calculateNextResendDelay(int currentOtpCount, EmailVerificationBackoffConfig config) {
        if (currentOtpCount <= config.getFixedAttempts()) {
            return config.getFixedIntervalSeconds();
        }
        
        // Exponential backoff: base * 2^(attempt - fixedAttempts - 1)
        int exponentialAttempt = currentOtpCount - config.getFixedAttempts() - 1;
        long delay = config.getExponentialBaseSeconds() * (long) Math.pow(2, exponentialAttempt);
        
        return Math.min(delay, config.getExponentialMaxSeconds());
    }

    /**
     * Result of resend check operation.
     */
    @Getter
    @AllArgsConstructor
    public static class ResendCheckResult {
        private final boolean allowed;
        private final LocalDateTime nextResendAt;
        private final int currentAttempt;
        private final int maxAttempts;
        private final long nextDelaySeconds;
        private final String errorMessage;
        
        public static ResendCheckResult allowed(int currentAttempt, int maxAttempts, long nextDelaySeconds) {
            return new ResendCheckResult(true, null, currentAttempt, maxAttempts, nextDelaySeconds, null);
        }
        
        public static ResendCheckResult mustWait(LocalDateTime nextResendAt, int currentAttempt, int maxAttempts) {
            return new ResendCheckResult(false, nextResendAt, currentAttempt, maxAttempts, 0, "MUST_WAIT");
        }
        
        public static ResendCheckResult maxAttemptsExceeded(int maxAttempts) {
            return new ResendCheckResult(false, null, maxAttempts, maxAttempts, 0, "MAX_EXCEEDED");
        }
    }
}
```

---

### Phase 4: Async Email Delivery Service

#### 4.1 Update `AsyncConfig.java`

Add a dedicated executor for email operations:

```java
@Bean(name = "emailExecutor")
public Executor emailExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(5);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("Async-Email-");
    executor.initialize();
    return executor;
}
```

#### 4.2 Create `EmailOtpDeliveryService.java`

**Location**: `modules/verification/services/EmailOtpDeliveryService.java`

```java
package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpDeliveryStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

/**
 * Handles async email delivery for OTP verification.
 * Runs in a separate thread after transaction commit.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailOtpDeliveryService {

    private final EmailSender emailSender;
    private final MessagingTemplateService messagingTemplateService;
    private final OtpRepo otpRepo;
    private final VerificationRepo verificationRepo;

    private static final String EMAIL_VERIFICATION_TEMPLATE_KEY = "email-verification-otp";

    /**
     * Send OTP email asynchronously.
     * Updates delivery status after attempt.
     */
    @Async("emailExecutor")
    @Transactional
    public void sendOtpEmailAsync(Long verificationId, Long otpId) {
        log.info("Starting async OTP email delivery for verificationId={}, otpId={}", verificationId, otpId);
        
        try {
            VerificationEntity verification = verificationRepo.findById(verificationId).orElse(null);
            OtpEntity otp = otpRepo.findById(otpId).orElse(null);
            
            if (verification == null || otp == null) {
                log.error("Verification or OTP not found: verificationId={}, otpId={}", verificationId, otpId);
                return;
            }
            
            // Build email content using template
            var template = messagingTemplateService.templateByKey(
                verification.getFacilityId(), 
                EMAIL_VERIFICATION_TEMPLATE_KEY
            );
            
            String subject;
            String body;
            
            if (template != null) {
                subject = template.getSubject();
                body = template.getContent()
                    .replace("{{otp}}", otp.getOtp())
                    .replace("{{expiresAt}}", formatDateTime(otp.getOtpExpiresAt()))
                    .replace("{{actionId}}", verification.getActionId());
            } else {
                // Fallback if template not found
                subject = "Your Verification Code";
                body = buildDefaultEmailBody(otp.getOtp(), otp.getOtpExpiresAt());
            }
            
            EmailSenderReq emailRequest = new EmailSenderReq();
            emailRequest.setTo(verification.getEmail());
            emailRequest.setSubject(subject);
            emailRequest.setBody(body);
            emailRequest.setType(EmailType.HTML);
            
            var result = emailSender.sendEmail(emailRequest);
            
            // Update delivery status
            if (result.isSuccess()) {
                otp.setDeliveryStatus(OtpDeliveryStatus.SUBMITTED);
                log.info("OTP email submitted successfully for actionId={}", verification.getActionId());
            } else {
                otp.setDeliveryStatus(OtpDeliveryStatus.SUBMISSION_FAILED);
                otp.setDeliveryFailReason(result.getMessage());
                log.error("OTP email submission failed for actionId={}: {}", 
                    verification.getActionId(), result.getMessage());
            }
            
            otpRepo.save(otp);
            
        } catch (Exception e) {
            log.error("Exception during OTP email delivery for verificationId={}, otpId={}", 
                verificationId, otpId, e);
            
            try {
                OtpEntity otp = otpRepo.findById(otpId).orElse(null);
                if (otp != null) {
                    otp.setDeliveryStatus(OtpDeliveryStatus.SUBMISSION_FAILED);
                    otp.setDeliveryFailReason(e.getMessage());
                    otpRepo.save(otp);
                }
            } catch (Exception ex) {
                log.error("Failed to update OTP delivery status", ex);
            }
        }
    }
    
    private String buildDefaultEmailBody(String otp, LocalDateTime expiresAt) {
        return String.format("""
            <html>
            <body style="font-family: Arial, sans-serif; padding: 20px;">
                <h2>Email Verification</h2>
                <p>Your verification code is:</p>
                <h1 style="color: #2563eb; letter-spacing: 5px;">%s</h1>
                <p>This code will expire at <strong>%s</strong>.</p>
                <p style="color: #6b7280; font-size: 12px;">
                    If you did not request this code, please ignore this email.
                </p>
            </body>
            </html>
            """, otp, formatDateTime(expiresAt));
    }
    
    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a"));
    }
}
```

---

### Phase 5: Repository Updates

#### 5.1 Update `VerificationRepo.java`

```java
package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;

import java.time.LocalDateTime;
import java.util.Optional;

public interface VerificationRepo extends JpaRepository<VerificationEntity, Long> {
    
    Optional<VerificationEntity> findByActionId(String actionId);
    
    /**
     * Count verifications by user (staff or patient) and intent within a time window.
     * Used for rate limiting.
     */
    @Query("""
        SELECT COUNT(v) FROM VerificationEntity v 
        WHERE ((:staffId IS NULL AND v.patientId = :patientId) 
               OR (:patientId IS NULL AND v.staffId = :staffId))
        AND v.intent = :intent 
        AND v.createdAt >= :since
        """)
    long countByUserAndIntentSince(
        @Param("staffId") Long staffId,
        @Param("patientId") Long patientId,
        @Param("intent") VerificationIntent intent,
        @Param("since") LocalDateTime since
    );
    
    /**
     * Find latest pending verification for a user with specific intent.
     * Useful for resuming an existing verification flow.
     */
    @Query("""
        SELECT v FROM VerificationEntity v 
        WHERE ((:staffId IS NULL AND v.patientId = :patientId) 
               OR (:patientId IS NULL AND v.staffId = :staffId))
        AND v.intent = :intent 
        AND v.status = :status
        AND v.expiresAt > :now
        ORDER BY v.createdAt DESC
        LIMIT 1
        """)
    Optional<VerificationEntity> findLatestActiveByUserAndIntent(
        @Param("staffId") Long staffId,
        @Param("patientId") Long patientId,
        @Param("intent") VerificationIntent intent,
        @Param("status") VerificationStatus status,
        @Param("now") LocalDateTime now
    );
}
```

---

### Phase 6: i18n Message Updates

#### 6.1 Add New Messages to `MIdentityAccess.java`

```java
//#region Email Verification - Enhanced Messages
// Initiation
email_verification_initiated_message("A verification code has been sent to {0}. Please check your inbox."),
email_verification_rate_limit_exceeded_detail("You have reached the maximum number of verification requests. Please try again in {0} minutes."),

// Resend
email_otp_resend_success_message("A new verification code has been sent to your email."),
email_otp_resend_must_wait_detail("Please wait {0} before requesting a new code."),
email_otp_resend_max_attempts_detail("You have reached the maximum number of resend attempts ({0}). Please start a new verification."),
email_otp_resend_remaining_message("You have {0} resend attempts remaining."),

// Verification
email_otp_verified_message("Your email has been verified successfully."),
email_otp_incorrect_remaining_detail("The code you entered is incorrect. You have {0} attempts remaining."),
email_otp_max_attempts_exceeded_detail("Too many incorrect attempts. Please request a new verification code."),

// Ownership
email_verification_not_yours_detail("This verification request does not belong to your account."),
//#endregion
```

---

### Phase 7: Refactored EmailVerificationService

#### 7.1 Complete Refactored `EmailVerificationService.java`

```java
package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class EmailVerificationService {

    private final AppMessageSource ms;
    private final UIDService uidService;
    private final OtpGenerator otpGenerator;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final EmailVerificationRateLimitService rateLimitService;
    private final EmailOtpDeliveryService emailDeliveryService;

    //#region 1. INITIATE VERIFICATION
    
    /**
     * Initiates email verification process.
     * 
     * Flow:
     * 1. Validate request (intent, email ownership)
     * 2. Check user-based rate limit
     * 3. Create verification and OTP records
     * 4. Schedule async email delivery after transaction commit
     * 5. Return response with backoff timing info
     */
    @Transactional
    public EmailVerificationInitRes initiateVerification(
            @NotNull RequestMetadata requestMetadata,
            @NotNull CurrentActor actor,
            @NotNull @Valid EmailVerificationInitReq req) {
        
        StringTrimmer.trimAllStringsToNull(req);
        Long facilityId = actor.getFacilityId();
        
        // Step 1: Validate request
        validateInitRequest(actor, req);
        
        // Step 2: Check rate limit (user-based)
        rateLimitService.checkInitiateRateLimit(
            facilityId, 
            actor.getType(), 
            actor.getId(), 
            req.getIntent()
        );
        
        // Step 3: Create verification and OTP
        LocalDateTime now = LocalDateTime.now();
        int sessionExpiryMinutes = idaConfigHelper.getEmailVerificationSessionExpiryMinutes(facilityId);
        int otpExpiryMinutes = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(facilityId);
        int maxOtps = idaConfigHelper.getEmailVerificationMaxOtpsPerSession(facilityId);
        
        VerificationEntity verification = createVerificationEntity(requestMetadata, actor, req, now, sessionExpiryMinutes);
        OtpEntity otp = createOtpEntity(verification, now, otpExpiryMinutes);
        
        // Step 4: Schedule async email after commit
        scheduleOtpEmailDelivery(verification.getVerificationId(), otp.getVerificationOtpId());
        
        // Step 5: Build response
        var backoffConfig = idaConfigHelper.getEmailVerificationBackoffConfig(facilityId);
        long nextDelaySeconds = rateLimitService.calculateNextResendDelay(1, backoffConfig);
        
        EmailVerificationInitRes response = new EmailVerificationInitRes();
        response.setActionId(verification.getActionId());
        response.setMaskedEmail(maskEmail(verification.getEmail()));
        response.setExpiresAt(verification.getExpiresAt());
        response.setNextResendAt(now.plusSeconds(nextDelaySeconds));
        response.setResendAttemptNumber(1);
        response.setMaxResendAttempts(maxOtps);
        response.setMessage(ms.get(MIdentityAccess.email_verification_initiated_message, maskEmail(verification.getEmail())));
        
        return response;
    }
    
    private VerificationEntity createVerificationEntity(
            RequestMetadata metadata, CurrentActor actor, EmailVerificationInitReq req,
            LocalDateTime now, int sessionExpiryMinutes) {
        
        VerificationEntity entity = new VerificationEntity();
        entity.setActionId(uidService.generateUID());
        entity.setFacilityId(actor.getFacilityId());
        
        if (actor.getType().isStaff()) {
            entity.setStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            entity.setPatientId(actor.getId());
        }
        
        entity.setIntent(req.getIntent());
        entity.setEmail(req.getEmail());
        entity.setStatus(VerificationStatus.PENDING);
        entity.setExpiresAt(now.plusMinutes(sessionExpiryMinutes));
        entity.setIpAddress(metadata.getIpAddress());
        entity.setUserAgent(metadata.getUserAgent());
        
        return verificationRepo.saveAndFlush(entity);
    }
    
    private OtpEntity createOtpEntity(VerificationEntity verification, LocalDateTime now, int otpExpiryMinutes) {
        int otpLength = idaConfigHelper.getEmailOtpLength(verification.getFacilityId());
        String plainOtp = otpGenerator.generateOtp(otpLength);
        
        OtpEntity entity = new OtpEntity();
        entity.setVerificationId(verification.getVerificationId());
        entity.setOtp(plainOtp);
        entity.setOtpExpiresAt(now.plusMinutes(otpExpiryMinutes));
        entity.setStatus(OtpStatus.SENT);
        entity.setDeliveryStatus(OtpDeliveryStatus.PENDING);
        entity.setAttempts(0);
        
        return otpRepo.saveAndFlush(entity);
    }
    
    //#endregion


    //#region 2. RESEND OTP
    
    /**
     * Resends OTP for an existing verification.
     * 
     * Flow:
     * 1. Find and validate verification
     * 2. Verify ownership
     * 3. Check backoff timing and max attempts
     * 4. Create new OTP, expire old one
     * 5. Schedule async email delivery
     * 6. Return response with updated timing
     */
    @Transactional
    public EmailOtpResendRes resendOtp(
            @NotNull CurrentActor actor,
            @NotNull @Valid EmailOtpResendReq req) {
        
        StringTrimmer.trimAllStringsToNull(req);
        
        // Step 1: Find verification
        VerificationEntity verification = findAndValidateVerification(req.getActionId(), "resend");
        
        // Step 2: Verify ownership
        validateOwnership(actor, verification);
        
        // Step 3: Check resend allowed (backoff + max attempts)
        long currentOtpCount = otpRepo.countByVerificationId(verification.getVerificationId());
        OtpEntity lastOtp = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verification.getVerificationId())
            .orElseThrow(() -> failResendOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_verification_request_not_found_detail))));
        
        var resendCheck = rateLimitService.checkResendAllowed(
            verification.getFacilityId(),
            verification.getVerificationId(),
            currentOtpCount,
            lastOtp.getCreatedAt()
        );
        
        if (!resendCheck.isAllowed()) {
            handleResendNotAllowed(resendCheck);
        }
        
        // Step 4: Expire old OTP, create new one
        expireOtp(lastOtp);
        LocalDateTime now = LocalDateTime.now();
        int otpExpiryMinutes = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(verification.getFacilityId());
        OtpEntity newOtp = createOtpEntity(verification, now, otpExpiryMinutes);
        
        // Step 5: Schedule async email
        scheduleOtpEmailDelivery(verification.getVerificationId(), newOtp.getVerificationOtpId());
        
        // Step 6: Build response
        int maxOtps = idaConfigHelper.getEmailVerificationMaxOtpsPerSession(verification.getFacilityId());
        int currentAttempt = (int) currentOtpCount + 1;
        
        var backoffConfig = idaConfigHelper.getEmailVerificationBackoffConfig(verification.getFacilityId());
        long nextDelaySeconds = rateLimitService.calculateNextResendDelay(currentAttempt, backoffConfig);
        
        EmailOtpResendRes response = new EmailOtpResendRes();
        response.setActionId(verification.getActionId());
        response.setNextResendAt(now.plusSeconds(nextDelaySeconds));
        response.setResendAttemptNumber(currentAttempt);
        response.setMaxResendAttempts(maxOtps);
        response.setRemainingResends(maxOtps - currentAttempt);
        response.setMessage(ms.get(MIdentityAccess.email_otp_resend_success_message));
        
        return response;
    }
    
    private void handleResendNotAllowed(EmailVerificationRateLimitService.ResendCheckResult check) {
        if ("MAX_EXCEEDED".equals(check.getErrorMessage())) {
            throw failResendOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_resend_max_attempts_detail, check.getMaxAttempts())
            ));
        } else {
            // Must wait - calculate remaining time
            long secondsRemaining = java.time.Duration.between(
                LocalDateTime.now(), 
                check.getNextResendAt()
            ).getSeconds();
            
            String waitTime = formatWaitTime(secondsRemaining);
            throw failResendOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_resend_must_wait_detail, waitTime)
            ));
        }
    }
    
    private void expireOtp(OtpEntity otp) {
        if (OtpStatus.SENT.equals(otp.getStatus())) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpRepo.save(otp);
        }
    }
    
    //#endregion


    //#region 3. VERIFY OTP
    
    /**
     * Verifies OTP and completes verification.
     * 
     * Flow:
     * 1. Find and validate verification
     * 2. Verify ownership
     * 3. Find latest OTP and validate
     * 4. Check attempts limit
     * 5. Verify OTP code
     * 6. Update verification and user status
     * 7. Return success response
     */
    @Transactional
    public EmailOtpVerifyRes verifyOtp(
            @NotNull CurrentActor actor,
            @NotNull @Valid EmailOtpVerifyReq req) {
        
        StringTrimmer.trimAllStringsToNull(req);
        
        // Step 1: Find verification
        VerificationEntity verification = findAndValidateVerification(req.getActionId(), "verify");
        
        // Step 2: Verify ownership
        validateOwnership(actor, verification);
        
        // Step 3: Find latest OTP
        OtpEntity otp = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verification.getVerificationId())
            .orElseThrow(() -> failVerifyOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_incorrect_code_detail))));
        
        // Validate OTP state
        if (!OtpStatus.SENT.equals(otp.getStatus())) {
            throw failVerifyOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }
        
        if (otp.isExpired()) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpRepo.save(otp);
            throw failVerifyOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_expired_detail)));
        }
        
        // Step 4: Check attempts limit
        int maxAttempts = idaConfigHelper.getEmailVerificationMaxVerifyAttemptsPerOtp(verification.getFacilityId());
        if (otp.getAttempts() >= maxAttempts) {
            otp.setStatus(OtpStatus.FAILED);
            otpRepo.save(otp);
            throw failVerifyOtp(HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_max_attempts_exceeded_detail)));
        }
        
        // Step 5: Verify OTP
        if (!otpGenerator.verifyOtp(req.getOtp(), otp.getOtp())) {
            otp.setAttempts(otp.getAttempts() + 1);
            int remainingAttempts = maxAttempts - otp.getAttempts();
            
            if (remainingAttempts <= 0) {
                otp.setStatus(OtpStatus.FAILED);
                otpRepo.save(otp);
                throw failVerifyOtp(HttpError.badRequest(
                    ms.get(MIdentityAccess.email_otp_max_attempts_exceeded_detail)));
            }
            
            otpRepo.save(otp);
            
            // Return failure with remaining attempts
            EmailOtpVerifyRes response = new EmailOtpVerifyRes();
            response.setActionId(verification.getActionId());
            response.setSuccess(false);
            response.setRemainingAttempts(remainingAttempts);
            response.setMessage(ms.get(MIdentityAccess.email_otp_incorrect_remaining_detail, remainingAttempts));
            
            throw failVerifyOtp(HttpError.badRequest(response.getMessage()));
        }
        
        // Step 6: Success - Update OTP and Verification
        LocalDateTime now = LocalDateTime.now();
        otp.setStatus(OtpStatus.VERIFIED);
        otp.setVerifiedAt(now);
        otpRepo.save(otp);
        
        verification.setStatus(VerificationStatus.VERIFIED);
        verification.setVerifiedAt(now);
        verificationRepo.save(verification);
        
        // Handle post-verification (update user email status)
        handlePostVerification(verification, actor.getType(), actor.getFacilityId(), actor.getId());
        
        // Step 7: Return success response
        EmailOtpVerifyRes response = new EmailOtpVerifyRes();
        response.setActionId(verification.getActionId());
        response.setSuccess(true);
        response.setRemainingAttempts(0);
        response.setMessage(ms.get(MIdentityAccess.email_otp_verified_message));
        
        return response;
    }
    
    //#endregion


    //#region Helper Methods
    
    private VerificationEntity findAndValidateVerification(String actionId, String operation) {
        VerificationEntity verification = verificationRepo.findByActionId(actionId).orElse(null);
        
        if (verification == null) {
            throw createOperationException(operation, HttpError.notFound(
                ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }
        
        if (verification.isRequestExpired()) {
            verification.setStatus(VerificationStatus.EXPIRED);
            verificationRepo.save(verification);
            throw createOperationException(operation, HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_request_expired_detail)));
        }
        
        if (!VerificationStatus.PENDING.equals(verification.getStatus())) {
            throw createOperationException(operation, HttpError.badRequest(
                ms.get(MIdentityAccess.email_otp_request_status_not_pending_detail)));
        }
        
        return verification;
    }
    
    private void validateOwnership(CurrentActor actor, VerificationEntity verification) {
        boolean isOwner = false;
        
        if (actor.getType().isStaff() && verification.getStaffId() != null) {
            isOwner = actor.getId().equals(verification.getStaffId());
        } else if (actor.getType().isPatient() && verification.getPatientId() != null) {
            isOwner = actor.getId().equals(verification.getPatientId());
        }
        
        if (!isOwner) {
            throw HttpException.fromError(
                ms.get(MIdentityAccess.email_otp_verification_failed_title),
                HttpError.forbidden(ms.get(MIdentityAccess.email_verification_not_yours_detail))
            );
        }
    }
    
    private void validateInitRequest(CurrentActor actor, EmailVerificationInitReq req) {
        VerificationIntent intent = req.getIntent();
        
        if (!intent.isEmailVerification()) {
            throw new UnsupportedOperationException("Intent " + intent + " not supported for email verification");
        }
        
        var userRes = findSelf(actor.getType(), actor.getFacilityId(), actor.getId());
        if (userRes.isError()) {
            throw failInitVerification(userRes.getError());
        }
        
        UserEntity user = userRes.getValue();
        String currentEmail = user.getEmail();
        
        if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            if (req.getEmail() != null && req.getEmail().equalsIgnoreCase(currentEmail)) {
                throw failInitVerification(HttpError.badRequest(
                    ms.get(MIdentityAccess.email_verification_email_must_be_not_same_as_current_detail)));
            }
        } else if (VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            if (currentEmail == null) {
                throw failInitVerification(HttpError.badRequest(
                    ms.get(MIdentityAccess.email_verification_account_must_have_email_detail)));
            }
            
            if (req.getEmail() == null || !req.getEmail().equalsIgnoreCase(currentEmail)) {
                throw failInitVerification(HttpError.badRequest(
                    ms.get(MIdentityAccess.email_must_match_be_same_as_current_email_detail)));
            }
            
            if (Boolean.TRUE.equals(user.getIsEmailVerified())) {
                throw failInitVerification(HttpError.badRequest(
                    ms.get(MIdentityAccess.email_verification_already_verified_detail)));
            }
        }
    }
    
    private void handlePostVerification(VerificationEntity verification, UserType userType, Long facilityId, Long userId) {
        var userRes = findSelf(userType, facilityId, userId);
        if (userRes.isError()) {
            throw failVerifyOtp(userRes.getError());
        }
        
        UserEntity user = userRes.getValue();
        VerificationIntent intent = verification.getIntent();
        LocalDateTime now = LocalDateTime.now();
        
        if (VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            user.setIsEmailVerified(true);
            user.setEmailVerifiedAt(now);
        } else if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            user.setEmail(verification.getEmail());
            user.setIsEmailVerified(true);
            user.setEmailVerifiedAt(now);
        }
        
        if (userType.isStaff()) {
            staffRepo.save((StaffEntity) user);
        } else if (userType.isPatient()) {
            patientRepo.save((PatientEntity) user);
        }
    }
    
    private void scheduleOtpEmailDelivery(Long verificationId, Long otpId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                emailDeliveryService.sendOtpEmailAsync(verificationId, otpId);
            }
        });
    }
    
    private ResEither<HttpError, UserEntity> findSelf(UserType userType, Long facilityId, Long userId) {
        if (userType.isStaff()) {
            var res = staffHelperService.findActiveSelfEither(facilityId, userId);
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        } else if (userType.isPatient()) {
            var res = patientHelperService.findActiveSelfEither(facilityId, userId);
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        }
        throw new UnsupportedOperationException("User type not supported: " + userType);
    }
    
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return email;
        String[] parts = email.split("@");
        String local = parts[0];
        String domain = parts[1];
        
        if (local.length() <= 2) {
            return local.charAt(0) + "***@" + domain;
        }
        return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + domain;
    }
    
    private String formatWaitTime(long seconds) {
        if (seconds < 60) {
            return seconds + " seconds";
        } else if (seconds < 3600) {
            long minutes = seconds / 60;
            return minutes + (minutes == 1 ? " minute" : " minutes");
        } else {
            long hours = seconds / 3600;
            return hours + (hours == 1 ? " hour" : " hours");
        }
    }
    
    private HttpException failInitVerification(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_verification_init_failed_title), error);
    }
    
    private HttpException failResendOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_resend_failed_title), error);
    }
    
    private HttpException failVerifyOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_verification_failed_title), error);
    }
    
    private HttpException createOperationException(String operation, HttpError error) {
        return switch (operation) {
            case "resend" -> failResendOtp(error);
            case "verify" -> failVerifyOtp(error);
            default -> failInitVerification(error);
        };
    }
    //#endregion
}
```

---

## Implementation Checklist

### Phase 1: Configuration (Estimated: 1 hour)
- [ ] Add new config keys to `IDAKeys.java`
- [ ] Add helper methods to `IDAConfigHelper.java`
- [ ] Create `EmailVerificationBackoffConfig.java` model

### Phase 2: Models (Estimated: 30 minutes)
- [ ] Update `EmailVerificationInitRes.java`
- [ ] Update `EmailOtpResendRes.java`
- [ ] Update `EmailOtpVerifyRes.java`

### Phase 3: Rate Limiting (Estimated: 1.5 hours)
- [ ] Create `EmailVerificationRateLimitService.java`
- [ ] Implement backoff calculation logic
- [ ] Add unit tests for backoff timing

### Phase 4: Async Email (Estimated: 1 hour)
- [ ] Add `emailExecutor` bean to `AsyncConfig.java`
- [ ] Create `EmailOtpDeliveryService.java`
- [ ] Add email template support

### Phase 5: Repository (Estimated: 30 minutes)
- [ ] Add `countByUserAndIntentSince()` to `VerificationRepo.java`
- [ ] Add `findLatestActiveByUserAndIntent()` to `VerificationRepo.java`

### Phase 6: i18n (Estimated: 30 minutes)
- [ ] Add new message keys to `MIdentityAccess.java`
- [ ] Add corresponding entries to `messages.properties`

### Phase 7: Service Refactor (Estimated: 2 hours)
- [ ] Refactor `EmailVerificationService.java`
- [ ] Add comprehensive error handling
- [ ] Add ownership validation
- [ ] Integrate rate limiting and backoff

### Phase 8: Testing (Estimated: 2 hours)
- [ ] Unit tests for rate limiting
- [ ] Unit tests for backoff calculation
- [ ] Integration tests for full flow

---

## Backoff Timing Example

| OTP # | Delay (seconds) | Delay (human readable) |
|-------|-----------------|------------------------|
| 1     | 30              | 30 seconds             |
| 2     | 30              | 30 seconds             |
| 3     | 30              | 30 seconds             |
| 4     | 60              | 1 minute               |
| 5     | 120             | 2 minutes              |
| 6     | 240             | 4 minutes              |
| 7     | 480             | 8 minutes              |
| 8     | 960             | 16 minutes             |
| 9     | 1920            | 32 minutes             |
| 10    | 3840            | 1 hour 4 minutes       |

With `exponentialMaxSeconds = 86400`, delays are capped at 24 hours.

---

## Configuration Defaults

| Config Key | Default Value | Description |
|------------|---------------|-------------|
| `session-expiry-minutes` | 30 | Verification session validity |
| `otp-expiry-minutes` | 10 | Individual OTP validity |
| `max-otps-per-session` | 10 | Maximum resend attempts |
| `max-verify-attempts-per-otp` | 3 | Wrong OTP attempts before fail |
| `rate-limit.window-minutes` | 60 | Sliding window for rate limit |
| `rate-limit.max-requests` | 10 | Max verifications per window |
| `backoff.fixed-attempts` | 3 | OTPs with fixed interval |
| `backoff.fixed-interval-seconds` | 30 | Fixed interval duration |
| `backoff.exponential-base-seconds` | 60 | Base for exponential growth |
| `backoff.exponential-max-seconds` | 86400 | Cap at 24 hours |

---

## Summary

This implementation plan provides:

1. **Professional Architecture**: Clean separation of concerns with dedicated services
2. **User-Based Rate Limiting**: Reliable protection using `userId` (no IP/user-agent dependencies)
3. **Exponential Backoff**: Progressive delays to prevent abuse while allowing legitimate retries
4. **Async Email Delivery**: Non-blocking email sending after transaction commit
5. **Comprehensive Error Messages**: i18n-based, user-friendly messages for all scenarios
6. **Configurable Everything**: All timings and limits are facility-configurable

Shall I proceed with implementing this plan?
