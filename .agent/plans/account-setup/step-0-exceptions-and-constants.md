# Step 0: Exceptions and Constants

**File:** `step-0-exceptions-and-constants.md`

## Goal

Create all new exception classes and configuration constants needed for the account setup verification system. This is the foundational step — all other steps depend on these exceptions being available.

---

## New Files to Create

### Exception Classes (12 new files)

#### 1. AccountSetupUserInactiveException.java

**Path:** `src/main/java/.../accountsetup/exceptions/AccountSetupUserInactiveException.java`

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

**Pattern:** Simple exception with default message, similar to `AccountSetupEntityNotFoundException`

---

#### 2. InvalidVerificationStepException.java

**Path:** `src/main/java/.../accountsetup/exceptions/InvalidVerificationStepException.java`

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

**Pattern:** Exception with field, similar to `AccountSetupStepNotMatchException`

---

#### 3. InvalidIdentifierException.java

**Path:** `src/main/java/.../accountsetup/exceptions/InvalidIdentifierException.java`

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

**Pattern:** Exception with default and custom message constructors, similar to `AccountSetupUserNotFoundException`

---

#### 4. IdentifierMismatchException.java

**Path:** `src/main/java/.../accountsetup/exceptions/IdentifierMismatchException.java`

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

**Pattern:** Simple exception with default message

---

#### 5. VerificationAlreadySkippedException.java

**Path:** `src/main/java/.../accountsetup/exceptions/VerificationAlreadySkippedException.java`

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

**Pattern:** Exception with field for the step

---

#### 6. VerificationSkipNotAllowedException.java

**Path:** `src/main/java/.../accountsetup/exceptions/VerificationSkipNotAllowedException.java`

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

**Pattern:** Exception with default and custom message constructors

---

#### 7. OtpSessionAlreadyVerifiedException.java

**Path:** `src/main/java/.../accountsetup/exceptions/OtpSessionAlreadyVerifiedException.java`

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

**Pattern:** Simple exception with default message

---

#### 8. OtpSessionExpiredException.java

**Path:** `src/main/java/.../accountsetup/exceptions/OtpSessionExpiredException.java`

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

**Pattern:** Simple exception with default message

---

#### 9. OtpCodeExpiredException.java

**Path:** `src/main/java/.../accountsetup/exceptions/OtpCodeExpiredException.java`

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

**Pattern:** Simple exception with default message

---

#### 10. OtpResendCooldownException.java

**Path:** `src/main/java/.../accountsetup/exceptions/OtpResendCooldownException.java`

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

**Pattern:** Exception with field to carry structured data for client response

---

#### 11. OtpRetryLimitExceededException.java

**Path:** `src/main/java/.../accountsetup/exceptions/OtpRetryLimitExceededException.java`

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

**Pattern:** Simple exception with default message

---

#### 12. IncorrectOtpException.java

**Path:** `src/main/java/.../accountsetup/exceptions/IncorrectOtpException.java`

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

**Pattern:** Exception with field to carry structured data for client response

---

#### 13. VerificationAlreadyCompletedException.java

**Path:** `src/main/java/.../accountsetup/exceptions/VerificationAlreadyCompletedException.java`

**Check first:** This may already exist. If it exists, no need to create.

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

**Pattern:** Exception with field for the step

---

## Existing Files to Modify

### AccountSetupKeys.java — Add New Configuration Keys

**Path:** `src/main/java/.../accountsetup/constants/AccountSetupKeys.java`

**Add these constants at the end of the class (after line 44):**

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

---

## Existing Exceptions to Reuse

The following exceptions already exist and should be used as-is:

| Exception | Path | Purpose |
|-----------|------|---------|
| `AccountSetupEntityNotFoundException` | `accountsetup/exceptions/` | AccountSetupEntity not found |
| `AccountSetupEntityExpiredException` | `accountsetup/exceptions/` | Session expired/inactive |
| `AccountSetupAlreadyCompletedException` | `accountsetup/exceptions/` | Setup completed on user entity |
| `AccountSetupStepNotMatchException` | `accountsetup/exceptions/` | Request step != computed step |
| `AccountSetupUserNotFoundException` | `accountsetup/exceptions/` | User not found by identifier |
| `OtpSessionNotFoundException` | `otpsession/exceptions/` | Session not found/ownership mismatch |

---

## Exception Catalogue Summary

| Exception | HTTP | Purpose | New? |
|-----------|------|---------|------|
| `AccountSetupUserNotFoundException` | 404 | User not found | ❌ Exists |
| `AccountSetupUserInactiveException` | 403 | User account inactive | ✅ New |
| `AccountSetupEntityNotFoundException` | 404 | Entity not found | ❌ Exists |
| `AccountSetupEntityExpiredException` | 410 | Session expired | ❌ Exists |
| `AccountSetupAlreadyCompletedException` | 400 | Setup completed | ❌ Exists |
| `InvalidVerificationStepException` | 400 | Invalid step | ✅ New |
| `AccountSetupStepNotMatchException` | 409 | Step mismatch | ❌ Exists |
| `InvalidIdentifierException` | 400 | Invalid format | ✅ New |
| `IdentifierMismatchException` | 400 | Identifier mismatch | ✅ New |
| `VerificationAlreadyCompletedException` | 400 | Step verified | ❓ Check |
| `VerificationAlreadySkippedException` | 400 | Step skipped | ✅ New |
| `VerificationSkipNotAllowedException` | 403 | Skip not allowed | ✅ New |
| `OtpSessionNotFoundException` | 404 | Session not found | ❌ Exists |
| `OtpSessionAlreadyVerifiedException` | 400 | Session verified | ✅ New |
| `OtpSessionExpiredException` | 410 | Session expired | ✅ New |
| `OtpCodeExpiredException` | 410 | Code expired | ✅ New |
| `OtpResendCooldownException` | 429 | Cooldown active | ✅ New |
| `OtpRetryLimitExceededException` | 429 | Max retries | ✅ New |
| `IncorrectOtpException` | 400 | Wrong OTP | ✅ New |

---

## Validation Logic

None — this step creates foundational exception classes with no validation logic.

---

## Happy Path

None — this step creates foundational exception classes with no happy path flow.

---

## Error Paths

None — this step creates foundational exception classes with no error handling.

---

## Design Decisions

### 1. Why OtpResendCooldownException carries nextResendAt?
Including the timestamp allows the frontend to display a countdown or disable the resend button until the cooldown expires, improving UX.

### 2. Why IncorrectOtpException carries remainingAttempts?
Allows the frontend to show the user how many attempts they have left, improving UX and security awareness.

### 3. Why VerificationSkipNotAllowedException has custom message constructor?
Allows providing specific context for why skip isn't allowed (primary vs config), aiding debugging and user feedback.

### 4. Why use @Getter on exceptions with fields?
Allows exception handlers to access structured data without exposing setters, maintaining immutability while enabling response mapping.

### 5. Why some exceptions extend AccountSetupException vs OtpSessionException?
- Account-setup-specific exceptions (init, skip, flow control) → `AccountSetupException`
- OTP-operation-specific exceptions (verify, resend) → `AccountSetupException` (not OtpSessionException) to keep exceptions in the accountsetup module for cohesive error handling

---

## TODOs

- [ ] Verify if `VerificationAlreadyCompletedException` already exists
- [ ] Confirm default values for new config properties (max retry: 5, session expiry: 60, OTP session expiry: 30, OTP code expiry: 10)
- [ ] Update application.properties or configuration files with default values

---

## Dependencies

**Depends on:** None — this is the foundational step

**Required by:** All subsequent steps (1-10) — these exceptions are used throughout the verification system

---

## Configuration Properties Reference

| Key | Type | Default | Used By |
|-----|------|---------|---------|
| `account-setup.otp-max-retry-attempts` | int | 5 | Verify |
| `account-setup.session-expiry-minutes` | int | 60 | Init |
| `account-setup.otp-session-expiry-minutes` | int | 30 | Init |
| `account-setup.otp-code-expiry-minutes` | int | 10 | Init |

---

## Implementation Order

1. Check if `VerificationAlreadyCompletedException` exists
2. Create all 12-13 new exception classes
3. Add 4 new constants to `AccountSetupKeys.java`
4. Verify compilation succeeds
