# Account Setup Verification — Master Plan

## Overview

Implement a production-grade account setup verification system for a healthcare application supporting both patients and staff. The system takes users from zero to fully configured accounts through sequential steps: Primary Verification → Secondary Verification → Set Password → Doctor Profile → Complete.

### Goals

1. **Strict separation of concerns**: Account setup initiation (creates entity) is separate from verification operations (creates OTP sessions)
2. **Consistent RESTful API**: All endpoints follow `/account-setup/` base with `/verification/` sub-path for OTP operations
3. **Comprehensive validation**: Every edge case has explicit exception handling
4. **Production-grade code**: Follow the exact patterns in `SetPasswordService` and `DoctorProfileSetupService`
5. **Unified responses**: All 8 operations return `AccountSetupState`

---

## Complete Endpoint Map

**8 endpoints total — final, do not rename or restructure:**

| Method | Path | Purpose | New? |
|--------|------|---------|------|
| POST | `/account-setup/init` | Create AccountSetupEntity from identifier | ✅ NEW |
| POST | `/account-setup/{accountSetupId}/verification/init` | Initiate OTP session | ✅ NEW |
| POST | `/account-setup/{accountSetupId}/verification/resend` | Resend OTP | ✅ NEW |
| POST | `/account-setup/{accountSetupId}/verification/verify` | Verify OTP | ✅ NEW |
| POST | `/account-setup/{accountSetupId}/verification/skip` | Skip secondary verification | ✅ NEW |
| POST | `/account-setup/{accountSetupId}/set-password` | Set password | ⚠️ WIRE existing |
| POST | `/account-setup/{accountSetupId}/setup-doctor-profile` | Doctor profile setup | ⚠️ WIRE existing |
| GET | `/account-setup/{accountSetupId}/current-state` | Get current state | ⚠️ WIRE existing |

---

## Critical Design Principle: Separation of Concerns

```
POST /account-setup/init
    ↓
    Creates AccountSetupEntity
    Returns accountSetupId
    Does NOT send OTP
    Does NOT create OTP session

---

POST /account-setup/{accountSetupId}/verification/init
    ↓
    Assumes AccountSetupEntity EXISTS
    Creates OtpSessionEntity + OtpCodeEntity
    Sends OTP (TODO)
```

**These are TWO separate operations with TWO separate endpoints.** They must never be merged.

Every endpoint under `/{accountSetupId}/...` assumes the entity already exists. If not → `AccountSetupEntityNotFoundException`.

---

## Service Layer Architecture

| Class | Responsibility | Public Methods |
|-------|---------------|----------------|
| `AccountSetupInitService` | Create AccountSetupEntity from identifier + userType | `initAccountSetup()` |
| `AccountSetupVerificationHelper` | Shared validation, resolution, OTP data building | `resolveVerificationMode()`, `resolveIdentifier()`, `resolveOtpSessionId()`, `isVerificationCompleted()`, `isVerificationSkipped()`, `canSkipVerification()`, `buildOtpSessionData()`, `resolvePhoneDeliveryChannel()`, `validateIdentifierFormat()` |
| `AccountSetupVerificationInitService` | Create OTP session for primary or secondary | `initVerification()` |
| `AccountSetupVerificationResendService` | Resend OTP — new code, same session | `resendOtp()` |
| `AccountSetupVerificationVerifyService` | Verify OTP, mark step complete | `verifyOtp()` |
| `AccountSetupVerificationSkipService` | Skip secondary verification | `skipVerification()` |
| `AccountSetupVerificationNotificationSenderService` | OTP sending (TODO placeholder) | `sendOtpEmail()`, `sendOtpSms()`, `sendOtpWhatsApp()` |

**Code Style Reference:** Follow `SetPasswordService` and `DoctorProfileSetupService` exactly:
- Annotations: `@Slf4j`, `@Service`, `@RequiredArgsConstructor`, `@Validated`
- `@Transactional` on all write methods
- `@NotBlank` / `@NotNull` on method parameters
- Entity fetch: `accountSetupStateService.requireActiveAccountSetupEntity(accountSetupId)`
- Step validation: `getCurrentState()` then compare `currentStep` with expected
- Return: `accountSetupStateService.getCurrentState(accountSetupId)` at the end

---

## Request Body Catalogue

All requests use Jakarta validation annotations.

### Account Setup Init
```java
public class AccountSetupInitRequest {
    @NotBlank(message = "Identifier is required")
    private String identifier;  // email or phone

    @NotNull(message = "User type is required")
    private UserType userType;  // STAFF or PATIENT
}
```

### Verification Init
```java
public class VerificationInitRequest {
    @NotNull(message = "Verification step is required")
    private AccountSetupStep verificationStep;  // PRIMARY_VERIFICATION or SECONDARY_VERIFICATION

    private String identifier;  // Optional: only for secondary if updating null identifier
}
```

### Resend OTP
```java
public class ResendOtpRequest {
    @NotNull(message = "Verification step is required")
    private AccountSetupStep verificationStep;

    @NotBlank(message = "OTP session ID is required")
    private String otpSessionId;
}
```

### Verify OTP
```java
public class VerifyOtpRequest {
    @NotNull(message = "Verification step is required")
    private AccountSetupStep verificationStep;

    @NotBlank(message = "OTP session ID is required")
    private String otpSessionId;

    @NotBlank(message = "OTP code is required")
    @Size(min = 6, max = 6, message = "OTP code must be 6 digits")
    private String otpCode;
}
```

### Skip Verification
```java
public class SkipVerificationRequest {
    @NotNull(message = "Verification step is required")
    private AccountSetupStep verificationStep;  // Must be SECONDARY_VERIFICATION
}
```

---

## Response Structure

**All 8 operations return `AccountSetupState` — no per-operation response types.**

```java
public class AccountSetupState {
    private String accountSetupId;
    private AccountSetupStep currentStep;              // NEW step after operation
    private VerificationStepState verificationStepState;  // null if not in verification step
}

public class VerificationStepState {
    private VerificationMode verificationMode;          // EMAIL or PHONE
    private String maskedIdentifier;                   // null if secondary identifier not yet set
    private OtpSessionData otpSessionData;             // null if no active OTP session
    private boolean mustVerify;                        // true for primary; from config for secondary
    private boolean isSkipped;                         // true if this step was skipped
}

public class OtpSessionData {
    private String otpSessionId;
    private LocalDateTime nextResendAt;                // currentOtpCode.createdAt + cooldownSeconds
    private Integer expiryMinutes;                     // calculated from otpCode.createdAt → expiresAt
}
```

---

## Exception Catalogue

| Exception | HTTP | Trigger | Used By |
|-----------|------|---------|---------|
| `AccountSetupUserNotFoundException` | 404 | User not found by identifier | Init |
| `AccountSetupUserInactiveException` | 403 | User account inactive | Init |
| `AccountSetupEntityNotFoundException` | 404 | AccountSetupEntity not found | All `/{accountSetupId}/` |
| `AccountSetupEntityExpiredException` | 410 | Session expired/inactive | All `/{accountSetupId}/` |
| `AccountSetupAlreadyCompletedException` | 400 | Setup completed on user entity | All |
| `InvalidVerificationStepException` | 400 | Step not PRIMARY or SECONDARY | Verification ops |
| `AccountSetupStepNotMatchException` | 409 | Request step != computed currentStep | Verification ops |
| `InvalidIdentifierException` | 400 | Identifier format invalid | Init |
| `IdentifierMismatchException` | 400 | Primary identifier != entity identifier | Verification Init |
| `VerificationAlreadyCompletedException` | 400 | Step already verified | Init, Verify, Skip |
| `VerificationAlreadySkippedException` | 400 | Step already skipped | Init, Skip |
| `VerificationSkipNotAllowedException` | 403 | Skip not allowed | Skip |
| `OtpSessionNotFoundException` | 404 | Session not found/ownership mismatch | Resend, Verify |
| `OtpSessionAlreadyVerifiedException` | 400 | Session already verified | Resend |
| `OtpSessionExpiredException` | 410 | OTP session expired | Resend, Verify |
| `OtpCodeExpiredException` | 410 | OTP code expired, session valid | Verify |
| `OtpResendCooldownException` | 429 | Resend within cooldown | Resend |
| `OtpRetryLimitExceededException` | 429 | Max retry attempts exceeded | Verify |
| `IncorrectOtpException` | 400 | Wrong OTP | Verify |

---

## Configuration Properties Catalogue

All properties defined in `AccountSetupKeys`, read via `AccountSetupConfigHelper`.

| Key | Type | Default | Used By |
|-----|------|---------|---------|
| `account-setup.staff-must-verify-email` | boolean | true | Verification Init, Skip |
| `account-setup.staff-must-verify-phone` | boolean | false | Verification Init, Skip |
| `account-setup.patient-must-verify-email` | boolean | true | Verification Init, Skip |
| `account-setup.patient-must-verify-phone` | boolean | true | Verification Init, Skip |
| `account-setup.otp-resend-cooldown-seconds` | long | 60 | Init, Resend |
| `account-setup.otp-max-retry-attempts` | int | 5 | Verify |
| `account-setup.staff-default-phone-verification-channel` | string | "SMS" | Init |
| `account-setup.patient-default-phone-verification-channel` | string | "SMS" | Init |
| `account-setup.session-expiry-minutes` | int | 60 | Init |
| `account-setup.otp-session-expiry-minutes` | int | 30 | Init |
| `account-setup.otp-code-expiry-minutes` | int | 10 | Init |

---

## Key Business Rules

### Primary vs. Secondary Verification

| Aspect | Primary | Secondary |
|--------|---------|-----------|
| Identifier source | Fixed at `/account-setup/init` — cannot change | May be null — user can provide at `/verification/init` |
| Can be skipped | **Never** | Yes, if `mustVerify` config is `false` |
| Identifier update on init | Not allowed → `IdentifierMismatchException` | Allowed if entity identifier is null |

### Verification Session Management
- **Init**: Always creates NEW `OtpSessionEntity` + `OtpCodeEntity`. Previous session for same mode → invalidate silently.
- **Resend**: Reuses `OtpSessionEntity`, creates NEW `OtpCodeEntity`.
- **Cooldown**: Based on `currentOtpCode.createdAt + cooldownSeconds`, not session createdAt.
- **Retry limit**: Tracked in `OtpSessionEntity.retryCount`, incremented on incorrect OTP.

### Skip Rules
- Only valid for `SECONDARY_VERIFICATION`
- Config `mustVerify = true` → not allowed
- Primary must be verified first
- Sets `emailVerificationSkippedAt` or `phoneVerificationSkippedAt` to `NOW`

---

## Entity Modifications

### OtpSessionEntity — Add Retry Tracking
```java
// OtpSessionConst.java — ADD:
public static final String COL_RETRY_COUNT = "otsn_retry_count";

// OtpSessionEntity.java — ADD:
@Column(name = OtpSessionConst.COL_RETRY_COUNT)
private Integer retryCount = 0;
```

### VerificationStepState — Add Skip Status
```java
// VerificationStepState.java — ADD:
private boolean isSkipped;  // true if this verification step was skipped
```

---

## Step Files Breakdown

| Step | File | Content |
|------|------|---------|
| 0 | `step-0-exceptions-and-constants.md` | All exception classes + config constants |
| 1 | `step-1-entity-modifications.md` | OtpSessionEntity.retryCount, VerificationStepState.isSkipped |
| 2 | `step-2-account-setup-init-service.md` | AccountSetupInitService — creates entity only |
| 3 | `step-3-verification-helper.md` | AccountSetupVerificationHelper — all shared logic |
| 4 | `step-4-verification-init-service.md` | AccountSetupVerificationInitService |
| 5 | `step-5-verification-resend-service.md` | AccountSetupVerificationResendService |
| 6 | `step-6-verification-verify-service.md` | AccountSetupVerificationVerifyService |
| 7 | `step-7-verification-skip-service.md` | AccountSetupVerificationSkipService |
| 8 | `step-8-notification-placeholder.md` | AccountSetupVerificationNotificationSenderService (TODO) |
| 9 | `step-9-request-models.md` | All request DTOs with validation |
| 10 | `step-10-controller-and-bff.md` | Controller + BFF for all 8 endpoints |

### Implementation Order (respecting dependencies)

```
Step 0: Exceptions + Constants (foundation)
    ↓
Step 1: Entity Modifications
    ↓
Step 9: Request Models (independent, but needed by controller)
    ↓
Step 2: AccountSetupInitService (no dependencies on other new services)
    ↓
Step 3: VerificationHelper (needed by all verification services)
    ↓
Steps 4, 5, 6, 7: Verification Services (depend on helper)
    ↓
Step 8: Notification Placeholder (independent)
    ↓
Step 10: Controller + BFF (depends on all services)
```

---

## All Scenarios — Validation Matrix

### Account Setup Init (`POST /account-setup/init`)

| Check | Failure Exception |
|-------|-------------------|
| Identifier format valid (email or phone) | `InvalidIdentifierException` |
| User exists by identifier + userType | `AccountSetupUserNotFoundException` |
| User is active | `AccountSetupUserInactiveException` |
| Account setup not completed on user entity | `AccountSetupAlreadyCompletedException` |

### All `/{accountSetupId}/` Endpoints (Account Setup Validations)

| Check | Failure Exception |
|-------|-------------------|
| AccountSetupEntity exists | `AccountSetupEntityNotFoundException` |
| Session active and not expired | `AccountSetupEntityExpiredException` |
| Account setup not completed | `AccountSetupAlreadyCompletedException` |
| verificationStep is PRIMARY or SECONDARY | `InvalidVerificationStepException` |
| Computed currentStep matches request verificationStep | `AccountSetupStepNotMatchException` |

### Verification Init (`POST /verification/init`)

| Check | Failure Exception |
|-------|-------------------|
| Step not already verified | `VerificationAlreadyCompletedException` |
| Step not already skipped | `VerificationAlreadySkippedException` |
| Primary: identifier matches entity | `IdentifierMismatchException` |
| Secondary: identifier format valid (if provided) | `InvalidIdentifierException` |

### Resend (`POST /verification/resend`)

| Check | Failure Exception |
|-------|-------------------|
| OTP session exists and matches entity's current session | `OtpSessionNotFoundException` |
| OTP session status is PENDING (not VERIFIED) | `OtpSessionAlreadyVerifiedException` |
| OTP session not expired | `OtpSessionExpiredException` |
| Cooldown period elapsed (createdAt + cooldown < NOW) | `OtpResendCooldownException` |

### Verify (`POST /verification/verify`)

| Check | Failure Exception |
|-------|-------------------|
| OTP session exists and matches entity | `OtpSessionNotFoundException` |
| OTP session not expired | `OtpSessionExpiredException` |
| Current OTP code not expired | `OtpCodeExpiredException` |
| Retry count < max attempts | `OtpRetryLimitExceededException` |
| OTP code matches exactly | `IncorrectOtpException` |

### Skip (`POST /verification/skip`)

| Check | Failure Exception |
|-------|-------------------|
| verificationStep is SECONDARY_VERIFICATION | `VerificationSkipNotAllowedException` |
| Config allows skip (mustVerify = false) | `VerificationSkipNotAllowedException` |
| Primary step already verified | `AccountSetupStepNotMatchException` |
| Step not already verified | `VerificationAlreadyCompletedException` |
| Step not already skipped | `VerificationAlreadySkippedException` |

---

## Critical File Paths

### Existing Files to Reference (Code Style Pattern)

**Services — strict reference for code style:**
- `src/main/java/.../accountsetup/services/SetPasswordService.java`
- `src/main/java/.../accountsetup/services/DoctorProfileSetupService.java`

**Other existing services:**
- `src/main/java/.../accountsetup/services/AccountSetupStateService.java`
- `src/main/java/.../accountsetup/services/AccountSetupConfigHelper.java`
- `src/main/java/.../otpsession/services/OtpSessionFetchHelper.java`

**Entities:**
- `src/main/java/.../accountsetup/entities/AccountSetupEntity.java`
- `src/main/java/.../otpsession/entities/OtpSessionEntity.java` (MODIFY)
- `src/main/java/.../otpsession/entities/OtpCodeEntity.java`
- `src/main/java/.../staffmgmt/entity/StaffEntity.java`
- `src/main/java/.../patientmgmt/entities/PatientEntity.java`

**Repos:**
- `src/main/java/.../staffmgmt/repos/StaffRepo.java`
- `src/main/java/.../patientmgmt/repos/PatientRepo.java`
- `src/main/java/.../accountsetup/repos/AccountSetupRepo.java`
- `src/main/java/.../otpsession/repos/OtpSessionRepo.java`
- `src/main/java/.../otpsession/repos/OtpCodeRepo.java`

**Utilities:**
- `src/main/java/.../core/utils/IdentifierUtil.java`

**Models (modify):**
- `src/main/java/.../accountsetup/models/VerificationStepState.java` (ADD isSkipped)
- `src/main/java/.../accountsetup/models/AccountSetupState.java`
- `src/main/java/.../accountsetup/models/AccountSetupStep.java`
- `src/main/java/.../accountsetup/models/VerificationMode.java`

**Constants (modify):**
- `src/main/java/.../accountsetup/constants/AccountSetupKeys.java` (ADD new keys)
- `src/main/java/.../otpsession/constants/OtpSessionConst.java` (ADD COL_RETRY_COUNT)

**Controllers (modify):**
- `src/main/java/.../controllers/AccountSetupController.java`
- `src/main/java/.../accountsetup/services/AccountSetupBffService.java`

### New Files to Create

**Services (7 files):**
1. `src/main/java/.../accountsetup/services/AccountSetupInitService.java`
2. `src/main/java/.../accountsetup/services/AccountSetupVerificationHelper.java`
3. `src/main/java/.../accountsetup/services/AccountSetupVerificationInitService.java`
4. `src/main/java/.../accountsetup/services/AccountSetupVerificationResendService.java`
5. `src/main/java/.../accountsetup/services/AccountSetupVerificationVerifyService.java`
6. `src/main/java/.../accountsetup/services/AccountSetupVerificationSkipService.java`
7. `src/main/java/.../accountsetup/services/AccountSetupVerificationNotificationSenderService.java`

**Exceptions (17 files):**
8. `src/main/java/.../accountsetup/exceptions/AccountSetupUserNotFoundException.java`
9. `src/main/java/.../accountsetup/exceptions/AccountSetupUserInactiveException.java`
10. `src/main/java/.../accountsetup/exceptions/InvalidVerificationStepException.java`
11. `src/main/java/.../accountsetup/exceptions/InvalidIdentifierException.java`
12. `src/main/java/.../accountsetup/exceptions/IdentifierMismatchException.java`
13. `src/main/java/.../accountsetup/exceptions/VerificationAlreadySkippedException.java`
14. `src/main/java/.../accountsetup/exceptions/VerificationSkipNotAllowedException.java`
15. `src/main/java/.../accountsetup/exceptions/OtpSessionAlreadyVerifiedException.java`
16. `src/main/java/.../accountsetup/exceptions/OtpSessionExpiredException.java`
17. `src/main/java/.../accountsetup/exceptions/OtpCodeExpiredException.java`
18. `src/main/java/.../accountsetup/exceptions/OtpResendCooldownException.java`
19. `src/main/java/.../accountsetup/exceptions/OtpRetryLimitExceededException.java`
20. `src/main/java/.../accountsetup/exceptions/IncorrectOtpException.java`

(Use existing: AccountSetupEntityNotFoundException, AccountSetupEntityExpiredException, AccountSetupAlreadyCompletedException, AccountSetupStepNotMatchException, OtpSessionNotFoundException, VerificationAlreadyCompletedException)

**Request Models (5 files):**
21. `src/main/java/.../accountsetup/models/AccountSetupInitRequest.java`
22. `src/main/java/.../accountsetup/models/VerificationInitRequest.java`
23. `src/main/java/.../accountsetup/models/ResendOtpRequest.java`
24. `src/main/java/.../accountsetup/models/VerifyOtpRequest.java`
25. `src/main/java/.../accountsetup/models/SkipVerificationRequest.java`

---

## Design Decisions & Rationale

### 1. Why Separate Init Endpoint?
**Decision:** `POST /account-setup/init` creates entity only; does NOT send OTP.

**Rationale:** Separation of concerns. Account setup initiation is about creating the session context. OTP sending is a verification concern. Keeping them separate allows:
- Client control over when to initiate verification
- Cleaner error handling (user lookup failures vs OTP failures)
- Ability to extend init with additional setup logic later

### 2. Why Always Create New Session on Init?
**Decision:** Verification init always creates fresh OtpSessionEntity, even if one exists.

**Rationale:** Any previous session is stale. Reusing could allow replay attacks or state confusion. Superseding old sessions is cleaner than checking state.

### 3. Why Reuse Session on Resend?
**Decision:** Resend reuses OtpSessionEntity, only creates new OtpCodeEntity.

**Rationale:** The session represents the verification attempt. Resend is just getting a new code for the same attempt. This preserves retry count and session history.

### 4. Why Cooldown Based on Code CreatedAt?
**Decision:** Cooldown uses `otpCode.createdAt + cooldownSeconds`, not session createdAt.

**Rationale:** User could wait 10 minutes then resend. Session is still valid, but we want to prevent rapid resends of the NEW code.

### 5. Why Skip is Separate Operation?
**Decision:** Skip is its own endpoint, not a flag on Init.

**Rationale:** Skip is an explicit user action. Separating it makes intent clear, allows distinct validation, and prevents accidentally skipping by including a flag in Init.

---

## Verification & Testing Strategy

### Unit Tests
Each service should have unit tests covering:
- All validation paths with expected exceptions
- Happy path with expected state transitions
- Edge cases (null identifiers, expired sessions, boundary conditions)

### Integration Tests
Test full flows:
1. **Complete flow:** Init → Verification Init → Resend → Verify → Set Password → Complete
2. **Skip flow:** Init → Primary Verify → Secondary Skip → Set Password
3. **Error flows:** Expired sessions, retry limits, cooldown violations

### Manual API Testing
Use Postman/curl to verify:
- Endpoint naming follows convention
- Request validation works (400 on invalid input)
- Response structure matches specification
- Exception messages are clear and actionable

---

## Dependencies Graph

```
Controller Layer
    ↓
BFF Service Layer
    ↓
Service Layer (Init, VerificationInit, Resend, Verify, Skip)
    ↓
Helper Service (Validation, Resolution)
    ↓
State Service, Repos, Config Service, Notification Service
```

**Dependency Order:** 0 → 1 → 9 → 2 → 3 → 4 → 5 → 6 → 7 → 8 → 10

---

## Step 0: Exceptions and Constants

**File:** `step-0-exceptions-and-constants.md`

### Goal

Create all new exception classes and configuration constants needed for the account setup verification system. This is the foundational step — all other steps depend on these exceptions being available.

### New Files to Create

#### Exception Classes (13 new files)

**1. AccountSetupUserInactiveException.java**
```
Path: src/main/java/.../accountsetup/exceptions/AccountSetupUserInactiveException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when a user account is inactive during account setup initiation.
 * Indicates the user exists but their account has been deactivated.
 */
public class AccountSetupUserInactiveException extends AccountSetupException {

    public AccountSetupUserInactiveException() {
        super("User account is inactive");
    }
}
```

**2. InvalidVerificationStepException.java**
```
Path: src/main/java/.../accountsetup/exceptions/InvalidVerificationStepException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when an invalid verification step is provided in a request.
 * Indicates the step is not PRIMARY_VERIFICATION or SECONDARY_VERIFICATION.
 */
@Getter
public class InvalidVerificationStepException extends AccountSetupException {

    private final AccountSetupStep providedStep;

    public InvalidVerificationStepException(AccountSetupStep providedStep) {
        super(String.format("Invalid verification step: %s. Must be PRIMARY_VERIFICATION or SECONDARY_VERIFICATION", providedStep));
        this.providedStep = providedStep;
    }
}
```

**3. InvalidIdentifierException.java**
```
Path: src/main/java/.../accountsetup/exceptions/InvalidIdentifierException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when a provided identifier has an invalid format.
 * Indicates the identifier is neither a valid email nor a valid phone number.
 */
public class InvalidIdentifierException extends AccountSetupException {

    public InvalidIdentifierException() {
        super("Invalid identifier format. Must be a valid email or phone number");
    }

    public InvalidIdentifierException(String message) {
        super(message);
    }
}
```

**4. IdentifierMismatchException.java**
```
Path: src/main/java/.../accountsetup/exceptions/IdentifierMismatchException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when a provided identifier doesn't match the entity's identifier during primary verification init.
 * Primary verification identifier is fixed at account setup creation and cannot be changed.
 */
public class IdentifierMismatchException extends AccountSetupException {

    public IdentifierMismatchException() {
        super("Identifier mismatch. Primary verification identifier cannot be changed");
    }
}
```

**5. VerificationAlreadySkippedException.java**
```
Path: src/main/java/.../accountsetup/exceptions/VerificationAlreadySkippedException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when attempting to initiate or verify a step that has already been skipped.
 * Indicates the user has already chosen to skip this verification step.
 */
@Getter
public class VerificationAlreadySkippedException extends AccountSetupException {

    private final AccountSetupStep step;

    public VerificationAlreadySkippedException(AccountSetupStep step) {
        super(String.format("Verification step %s was already skipped", step));
        this.step = step;
    }
}
```

**6. VerificationSkipNotAllowedException.java**
```
Path: src/main/java/.../accountsetup/exceptions/VerificationSkipNotAllowedException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when attempting to skip a verification step that is not allowed to be skipped.
 * This occurs when: (1) trying to skip primary verification, or (2) config requires verification.
 */
public class VerificationSkipNotAllowedException extends AccountSetupException {

    public VerificationSkipNotAllowedException() {
        super("Verification step cannot be skipped");
    }

    public VerificationSkipNotAllowedException(String reason) {
        super(reason);
    }
}
```

**7. OtpSessionAlreadyVerifiedException.java**
```
Path: src/main/java/.../accountsetup/exceptions/OtpSessionAlreadyVerifiedException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when attempting to resend OTP for a session that is already verified.
 * Indicates the OTP session has been successfully verified and cannot be modified.
 */
public class OtpSessionAlreadyVerifiedException extends AccountSetupException {

    public OtpSessionAlreadyVerifiedException() {
        super("OTP session is already verified");
    }
}
```

**8. OtpSessionExpiredException.java**
```
Path: src/main/java/.../accountsetup/exceptions/OtpSessionExpiredException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when an OTP session has expired.
 * Indicates the session exists but its expiry time has passed.
 */
public class OtpSessionExpiredException extends AccountSetupException {

    public OtpSessionExpiredException() {
        super("OTP session has expired");
    }
}
```

**9. OtpCodeExpiredException.java**
```
Path: src/main/java/.../accountsetup/exceptions/OtpCodeExpiredException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when the current OTP code has expired but the session is still valid.
 * Indicates the user should request a new OTP code via the resend endpoint.
 */
public class OtpCodeExpiredException extends AccountSetupException {

    public OtpCodeExpiredException() {
        super("OTP code has expired. Please request a new code");
    }
}
```

**10. OtpResendCooldownException.java**
```
Path: src/main/java/.../accountsetup/exceptions/OtpResendCooldownException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import java.time.LocalDateTime;

/**
 * Thrown when attempting to resend OTP before the cooldown period has elapsed.
 * Carries the nextResendAt timestamp to inform the client when retry is allowed.
 */
@Getter
public class OtpResendCooldownException extends AccountSetupException {

    private final LocalDateTime nextResendAt;

    public OtpResendCooldownException(LocalDateTime nextResendAt) {
        super(String.format("Please wait before resending. Next resend available at: %s", nextResendAt));
        this.nextResendAt = nextResendAt;
    }
}
```

**11. OtpRetryLimitExceededException.java**
```
Path: src/main/java/.../accountsetup/exceptions/OtpRetryLimitExceededException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when the maximum number of OTP retry attempts has been exceeded.
 * Indicates the user has made too many incorrect OTP attempts for this session.
 */
public class OtpRetryLimitExceededException extends AccountSetupException {

    public OtpRetryLimitExceededException() {
        super("Maximum OTP retry attempts exceeded. Please initiate a new verification session");
    }
}
```

**12. IncorrectOtpException.java**
```
Path: src/main/java/.../accountsetup/exceptions/IncorrectOtpException.java
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;

/**
 * Thrown when the submitted OTP code doesn't match the expected value.
 * Carries the remaining attempts count to inform the client.
 */
@Getter
public class IncorrectOtpException extends AccountSetupException {

    private final int remainingAttempts;

    public IncorrectOtpException(int remainingAttempts) {
        super(String.format("Incorrect OTP code. %d attempts remaining", remainingAttempts));
        this.remainingAttempts = remainingAttempts;
    }
}
```

**13. VerificationAlreadyCompletedException.java**
```
Path: src/main/java/.../accountsetup/exceptions/VerificationAlreadyCompletedException.java (if not exists)
```
```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when attempting to initiate or modify a verification step that's already completed.
 * Indicates the step has been successfully verified and cannot be modified.
 */
@Getter
public class VerificationAlreadyCompletedException extends AccountSetupException {

    private final AccountSetupStep step;

    public VerificationAlreadyCompletedException(AccountSetupStep step) {
        super(String.format("Verification step %s is already completed", step));
        this.step = step;
    }
}
```

### Existing Files to Modify

#### AccountSetupKeys.java — Add New Configuration Keys
```
Path: src/main/java/.../accountsetup/constants/AccountSetupKeys.java
```

**Add these constants to the class:**
```java
/**
 * Maximum number of retry attempts allowed for OTP verification.
 */
public static final String OTP_MAX_RETRY_ATTEMPTS = "account-setup.otp-max-retry-attempts";

/**
 * Account setup session expiry time in minutes.
 */
public static final String SESSION_EXPIRY_MINUTES = "account-setup.session-expiry-minutes";

/**
 * OTP session expiry time in minutes.
 */
public static final String OTP_SESSION_EXPIRY_MINUTES = "account-setup.otp-session-expiry-minutes";

/**
 * OTP code expiry time in minutes.
 */
public static final String OTP_CODE_EXPIRY_MINUTES = "account-setup.otp-code-expiry-minutes";
```

#### OtpSessionConst.java — Add Retry Count Column
```
Path: src/main/java/.../otpsession/constants/OtpSessionConst.java
```

**Add this constant to the class:**
```java
/**
 * Column name for retry count tracking on OTP session.
 */
public static final String COL_RETRY_COUNT = "otsn_retry_count";
```

### Validation Logic

None — this step creates foundational classes with no validation logic.

### Happy Path

None — this step creates foundational classes with no happy path flow.

### Error Paths

None — this step creates foundational classes with no error handling.

### Design Decisions

**1. Why OtpResendCooldownException carries nextResendAt?**
Including the timestamp allows the frontend to display a countdown or disable the resend button until the cooldown expires, improving UX.

**2. Why IncorrectOtpException carries remainingAttempts?**
Allows the frontend to show the user how many attempts they have left, improving UX and security awareness.

**3. Why VerificationSkipNotAllowedException has custom message constructor?**
Allows providing specific context for why skip isn't allowed (primary vs config), aiding debugging and user feedback.

**4. Why use @Getter on exceptions with fields?**
Allows exception handlers to access structured data without exposing setters, maintaining immutability while enabling response mapping.

### TODOs

None — all exceptions are complete implementations.

### Dependencies

None — this is the foundational step with no dependencies on other steps.
