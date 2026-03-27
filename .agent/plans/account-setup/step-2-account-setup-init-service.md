# Step 2: Account Setup Init Service

**File:** `step-2-account-setup-init-service.md`

## Goal

Create `AccountSetupInitService` to handle the `POST /account-setup/init` endpoint. This service:
1. Validates the identifier format (email or phone)
2. Fetches the user by identifier and userType
3. Checks if user is active
4. Checks if account setup is already completed
5. Creates a new `AccountSetupEntity`
6. Returns the current state

---

## New Files to Create

### 1. AccountSetupInitService.java

**Path:** `src/main/java/.../accountsetup/services/AccountSetupInitService.java`

```java
package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupAlreadyCompletedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupUserInactiveException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupUserNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.InvalidIdentifierException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.core.uuid.UuidHelper;

import java.time.LocalDateTime;

/**
 * Service for handling account setup initiation.
 * Creates AccountSetupEntity from identifier (email or phone) and userType.
 * Does NOT send OTP - that's handled by verification init endpoint.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupInitService {

   private final StaffRepo staffRepo;
   private final PatientRepo patientRepo;
   private final AccountSetupRepo accountSetupRepo;
   private final AccountSetupStateService accountSetupStateService;
   private final AccountSetupConfigHelper accountSetupConfigHelper;

   /**
    * Initiates account setup for a user.
    * Validates identifier format, fetches user, checks status, and creates AccountSetupEntity.
    *
    * @param identifier The email or phone number of the user
    * @param userType   STAFF or PATIENT
    * @param request    HttpServletRequest for IP and user agent
    * @return AccountSetupState with current step (always PRIMARY_VERIFICATION)
    * @throws InvalidIdentifierException           if identifier format is invalid
    * @throws AccountSetupUserNotFoundException    if user not found
    * @throws AccountSetupUserInactiveException    if user account is inactive
    * @throws AccountSetupAlreadyCompletedException if account setup already completed
    */
   @Transactional
   public AccountSetupState initAccountSetup(
           @NotBlank String identifier,
           @NotNull UserType userType,
           @NotNull HttpServletRequest request
   ) {
      // 1. Validate identifier format
      IdentifierType identifierType = IdentifierUtil.getIdentifierType(identifier);
      if (identifierType == null) {
         throw new InvalidIdentifierException();
      }

      // 2. Fetch user by identifier and userType
      UserEntity userEntity = fetchUser(identifier, userType);
      if (userEntity == null) {
         throw new AccountSetupUserNotFoundException(
                 String.format("User not found with identifier: %s and type: %s", identifier, userType)
         );
      }

      // 3. Check if user is active
      if (!Boolean.TRUE.equals(userEntity.getIsActive())) {
         throw new AccountSetupUserInactiveException();
      }

      // 4. Check if account setup is already completed
      if (Boolean.TRUE.equals(userEntity.getAccountSetupCompleted())) {
         throw new AccountSetupAlreadyCompletedException();
      }

      // 5. Create AccountSetupEntity
      AccountSetupEntity entity = createAccountSetupEntity(
              userEntity,
              userType,
              VerificationMode.valueOf(identifierType.name()),
              request
      );
      accountSetupRepo.save(entity);

      log.info("Account setup initiated for userType: {}, identifier: {}, accountSetupId: {}",
              userType, identifier, entity.getAccountSetupId());

      // 6. Return current state
      return accountSetupStateService.getCurrentState(entity.getAccountSetupId());
   }

   /**
    * Fetches user (staff or patient) by identifier.
    * Uses repo methods that search by email or phone.
    * Returns UserEntity interface implemented by both StaffEntity and PatientEntity.
    */
   private UserEntity fetchUser(String identifier, UserType userType) {
      if (UserType.STAFF.equals(userType)) {
         return staffRepo.findFirstByEmailOrPhone(identifier, identifier).orElse(null);
      }

      if (UserType.PATIENT.equals(userType)) {
         return patientRepo.findFirstByEmailOrPhone(identifier, identifier).orElse(null);
      }

      throw new IllegalArgumentException("Unsupported userType: " + userType);
   }

   /**
    * Creates AccountSetupEntity from user entity.
    * Generates 32-char UUID for accountSetupId.
    * Sets expiry based on config.
    * Casts UserEntity to concrete types to access specific fields.
    */
   private AccountSetupEntity createAccountSetupEntity(
           UserEntity userEntity,
           UserType userType,
           VerificationMode primaryVerificationMode,
           HttpServletRequest request
   ) {
      String accountSetupId = UuidHelper.getTimeBasedUuid().toString().replace("-", "");

      String userId;
      Long facilityId;
      String email;
      String phone;

      if (UserType.STAFF.equals(userType)) {
         StaffEntity staff = (StaffEntity) userEntity;
         userId = String.valueOf(staff.getStaffId());
         facilityId = staff.getFacilityId();
         email = staff.getEmail();
         phone = staff.getPhone();
      } else if (UserType.PATIENT.equals(userType)) {
         PatientEntity patient = (PatientEntity) userEntity;
         userId = patient.getPatientId();
         facilityId = patient.getFacilityId();
         email = patient.getEmail();
         phone = patient.getPhone();
      } else {
         throw new IllegalArgumentException("Unsupported userType: " + userType);
      }

      AccountSetupEntity entity = new AccountSetupEntity();
      entity.setAccountSetupId(accountSetupId);
      entity.setUserType(userType);
      entity.setUserId(userId);
      entity.setFacilityId(facilityId);
      entity.setEmail(email);
      entity.setPhone(phone);
      entity.setPrimaryVerificationMode(primaryVerificationMode);
      entity.setExpiresAt(LocalDateTime.now().plusMinutes(
              accountSetupConfigHelper.getAccountSetupSessionExpiryMinutes(facilityId)
      ));
      entity.setIpAddress(request.getRemoteAddr());
      entity.setUserAgent(request.getHeader("User-Agent"));
      entity.setIsActive(true);

      return entity;
   }
}
```

---

## Existing Files to Modify

### 1. AccountSetupConfigHelper.java — Add Session Expiry Config

**Path:** `src/main/java/.../accountsetup/services/AccountSetupConfigHelper.java`

**Add this method and default value:**

```java
private static final int DEFAULT_SESSION_EXPIRY_MINUTES = 60;

/**
 * Get account setup session expiry time in minutes.
 *
 * @param facilityId The facility ID
 * @return Session expiry minutes
 */
public int getSessionExpiryMinutes(@NotNull Long facilityId) {
    return configService.getIntValue(
            facilityId,
            AccountSetupKeys.SESSION_EXPIRY_MINUTES,
            DEFAULT_SESSION_EXPIRY_MINUTES
    );
}
```

---

## Flow Chart (from user requirement)

```
Input: identifier, userType: STAFF | PATIENT
    ↓
Use IdentifierUtil.getIdentifierType for determining it is email or phone
    ↓
Fetch user by identifier and type - Return UserEntity (StaffEntity | PatientEntity)
    Also Check Account is Active using entities isActive = true column
    ↓
Check Account Setup Completed Flag Stored in the StaffEntity or PatientEntity
    ↓
    ├── Completed → AccountSetupAlreadyCompletedException
    ├── Not Found → AccountSetupUserNotFoundException
    └── Valid → Create AccountSetupEntity
        ↓
        Create AccountSetupEntity with data:
        - accountSetupId: 32 char UUID PK
        - userType: STAFF | PATIENT
        - userId: varchar(20)
        - email: varchar(60) - email or null
        - phone: varchar(15) - phone or null
        - primaryVerificationMode: EMAIL | PHONE (from identifier provided)
        - expiresAt: After 1 hour (based on config)
        - ipAddress: REQUIRED
        - userAgent: REQUIRED
        - isActive: true
        ↓
    Return Current State Response
```

---

## Exception Catalogue

| Exception | Trigger |
|-----------|---------|
| `InvalidIdentifierException` | `IdentifierUtil.getIdentifierType()` returns null |
| `AccountSetupUserNotFoundException` | User not found by identifier + userType |
| `AccountSetupUserInactiveException` | `isActive` is false or null |
| `AccountSetupAlreadyCompletedException` | `accountSetupCompleted` is true |

---

## Validation Matrix

| Check | Method | Exception |
|-------|--------|-----------|
| Identifier format valid | `IdentifierUtil.getIdentifierType()` | `InvalidIdentifierException` |
| User exists | `fetchUser()` returns null | `AccountSetupUserNotFoundException` |
| User is active | `userEntity.getIsActive()` | `AccountSetupUserInactiveException` |
| Setup not completed | `userEntity.getAccountSetupCompleted()` | `AccountSetupAlreadyCompletedException` |

---

## Happy Path

1. User provides valid email/phone and userType
2. `IdentifierUtil.getIdentifierType()` returns `EMAIL` or `PHONE`
3. User found in database (StaffEntity or PatientEntity)
4. User has `isActive = true`
5. User has `accountSetupCompleted = false`
6. `AccountSetupEntity` created with:
   - Generated 32-char `accountSetupId`
   - `primaryVerificationMode` from identifier type
   - `expiresAt = NOW + 60 minutes` (configurable)
   - `ipAddress` from request
   - `userAgent` from request
7. Entity saved to database
8. Return `AccountSetupState` with `currentStep = PRIMARY_VERIFICATION`

---

## Design Decisions

**1. Why use `findFirstByEmailOrPhone` instead of separate calls?**
The repo method already handles searching by both email and phone efficiently. No need to make two separate queries.

**2. Why generate 32-char UUID instead of using database auto-increment?**
- UUID is harder to guess (security)
- No coordination needed between multiple instances
- Consistent with other entities in the system (OtpSessionEntity uses similar pattern)

**3. Why store both email and phone in AccountSetupEntity even though only one is the primary identifier?**
Secondary verification may use the other identifier. Having both stored allows the system to know which identifiers are available for this user.

**4. Why not send OTP in this endpoint?**
Separation of concerns. Account setup initiation is about creating the session context. OTP sending is a verification concern. The client controls when to initiate verification by calling `/verification/init`.

**5. Why return AccountSetupState instead of just accountSetupId?**
Consistency - all endpoints return `AccountSetupState`. The frontend gets everything it needs in one response (accountSetupId, currentStep, verificationStepState).

---

## Dependencies

**Depends on:**
- Step 0 (exceptions and constants) - `InvalidIdentifierException`, `AccountSetupUserNotFoundException`, `AccountSetupUserInactiveException`, `AccountSetupAlreadyCompletedException`

**Required by:**
- Step 10 (Controller and BFF) - will call this service

---

## TODOs

- [ ] Verify `UuidHelper.getTimeBasedUuid()` is available or find alternative UUID generation
- [ ] Confirm `request.getRemoteAddr()` is sufficient or if X-Forwarded-For header handling is needed
- [ ] Add logging at appropriate levels
- [ ] Consider if we need to invalidate any existing AccountSetupEntity for this user

---

## Database Schema

No new tables. Uses existing `account_setup` table.

---

## Testing Strategy

### Unit Tests
1. **Invalid identifier format** → `InvalidIdentifierException`
2. **User not found** → `AccountSetupUserNotFoundException`
3. **User inactive** → `AccountSetupUserInactiveException`
4. **Account setup completed** → `AccountSetupAlreadyCompletedException`
5. **Happy path - staff with email** → entity created, correct fields
6. **Happy path - staff with phone** → entity created, correct fields
7. **Happy path - patient with email** → entity created, correct fields
8. **Happy path - patient with phone** → entity created, correct fields

### Integration Tests
1. Full flow: Init → Verification Init → Verify → Set Password
2. Verify `expiresAt` is set correctly based on config
3. Verify `ipAddress` and `userAgent` are captured
4. Verify 32-char UUID is generated

---

## File Paths Reference

**New File:**
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/accountsetup/services/AccountSetupInitService.java`

**Modify:**
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/accountsetup/services/AccountSetupConfigHelper.java`

**Dependencies (already exist):**
- `src/main/java/sentia/aryamba/clinic_mgmt/core/utils/IdentifierUtil.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/staffmgmt/repos/StaffRepo.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/patientmgmt/repos/PatientRepo.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/accountsetup/repos/AccountSetupRepo.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/accountsetup/services/AccountSetupStateService.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/accountsetup/constants/AccountSetupKeys.java`
