package sentia.aryamba.clinic_mgmt.modules.authentication.services;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.authentication.exceptions.AccountInactiveException;
import sentia.aryamba.clinic_mgmt.modules.authentication.exceptions.AccountNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.authentication.exceptions.AccountRoleInactiveException;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.ActiveUserRes;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.repos.LoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class AuthHelperService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final RoleRepo roleRepo;
    private final AuthConfig authConfig;
    private final PasswordService passwordService;
    private final StaffConfig staffConfig;
    private final PatientConfig patientConfig;
    private final LoginSessionRepo sessionRepo;
    private final UIDService uidService;
    private final AuthDtoBuilder authDtoBuilder;

    //#region Find Active User By Identifier and Type

    /**
     * Finds an active user by email/phone identifier and user type (STAFF/PATIENT).
     * Returns user with active role for staff, role is null for patients.
     * Code Review: DONE
     *
     * @throws AccountNotFoundException     if user not found
     * @throws AccountInactiveException     if user account is inactive
     * @throws AccountRoleInactiveException if staff's role is inactive
     */
    public ActiveUserRes findActiveUserByIdentifierAndType(@NotNull Long facilityId, @NotNull UserType userType, @NotBlank String identifier) throws AccountNotFoundException, AccountInactiveException, AccountRoleInactiveException {
        IdentifierType identifierType = IdentifierUtil.getIdentifierType(identifier);
        if (identifierType == null || (!IdentifierType.PHONE.equals(identifierType) && !IdentifierType.EMAIL.equals(identifierType))) {
            throw new IllegalArgumentException("Invalid identifier type");
        }

        UserEntity userEntity = null;
        RoleEntity roleEntity = null;

        if (UserType.STAFF.equals(userType)) {
            StaffEntity staffEntity;
            if (IdentifierType.EMAIL.equals(identifierType)) {
                staffEntity = staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, identifier).orElseThrow(() -> new AccountNotFoundException("Staff not found with email: " + identifier));
            } else {
                staffEntity = staffRepo.findFirstByFacilityIdAndPhone(facilityId, identifier).orElseThrow(() -> new AccountNotFoundException("Staff not found with phone: " + identifier));
            }
            if (Boolean.FALSE.equals(staffEntity.getIsActive())) {
                throw new AccountInactiveException(staffEntity);
            }
            RoleEntity roleEntityTemp = roleRepo.findByFacilityIdAndRoleId(facilityId, staffEntity.getRoleId()).orElse(null);
            if (roleEntityTemp == null) {
                throw new IllegalStateException("Role not found with ID: " + staffEntity.getRoleId());
            }
            if (Boolean.FALSE.equals(roleEntityTemp.getIsActive())) {
                throw new AccountRoleInactiveException(staffEntity, roleEntityTemp);
            }
            userEntity = staffEntity;
            roleEntity = roleEntityTemp;
        } else if (UserType.PATIENT.equals(userType)) {
            PatientEntity patientEntity;
            if (IdentifierType.EMAIL.equals(identifierType)) {
                patientEntity = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, identifier).orElseThrow(() -> new AccountNotFoundException("Patient not found with email: " + identifier));
            } else {
                patientEntity = patientRepo.findFirstByFacilityIdAndPhone(facilityId, identifier).orElseThrow(() -> new AccountNotFoundException("Patient not found with phone: " + identifier));
            }
            if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
                throw new AccountInactiveException(patientEntity);
            }
            userEntity = patientEntity;
        }
        return new ActiveUserRes(userEntity, roleEntity);
    }
    //#endregion


    //#region Password Validation

    /**
     * Check if the provided plain password matches the stored hashed password.
     * If master password is enabled and matches, it returns true regardless of the hashed password.
     * Code Review: DONE
     */
    public boolean isPasswordMatch(@NotBlank String planPassword, String hashedPassword) {
        String masterPassword = StringUtils.trimToNull(authConfig.getMasterPassword());
        boolean isMasterPasswordEnabled = authConfig.isMasterPasswordEnabled();
        if (isMasterPasswordEnabled && planPassword.equals(masterPassword)) {
            return true;
        }
        if (hashedPassword == null) {
            return false;
        }
        return passwordService.matches(planPassword, hashedPassword);
    }
    //#endregion


    //#region Create Login Session

    /**
     * Creates a login session for the authenticated user.
     * Code Review: DONE
     *
     * @return LoginRes containing user details and auth token
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public LoginRes createLoginSession(@NotNull UserEntity userEntity, RoleEntity roleEntity, @NotBlank String identifier, @NotNull @Valid RequestMetadata requestMetadata) {
        UserType userType = userEntity.getUserType();

        // Logout from all active sessions if configured
        logoutFromAllActiveSessionsIfNeeded(userEntity, userType);

        LocalDateTime now = LocalDateTime.now();

        // Compute ExpiresAt based on user type specific TTL configuration
        Duration expiryTtl = UserType.STAFF.equals(userType) ? staffConfig.getSessionTtl() : patientConfig.getSessionTtl();
        LocalDateTime expiresAt = now.plus(expiryTtl);

        // Create new login session
        LoginSessionEntity session = new LoginSessionEntity();

        // Set userType and staffId/patientId based on user type
        session.setUserType(userType);
        session.setIdentifier(identifier);
        if (UserType.STAFF.equals(userType)) {
            StaffEntity staff = (StaffEntity) userEntity;
            session.setStaffId(staff.getStaffId());
            session.setPatientId(null);
        } else {
            PatientEntity patient = (PatientEntity) userEntity;
            session.setStaffId(null);
            session.setPatientId(patient.getPatientId());
        }

        // Secret, Login At, ExpiresAt, LogoutAt
        session.setSecretKey(uidService.generateUID());
        session.setLoginAt(now);
        session.setExpiresAt(expiresAt);

        // IP Address and User Agent
        session.setIpAddress(requestMetadata.getIpAddress());
        session.setUserAgent(requestMetadata.getUserAgent());

        session = sessionRepo.save(session);
        return authDtoBuilder.buildLoginRes(userEntity, roleEntity, session);
    }

    /**
     * Logout from all active sessions for the given user by deactivating them in bulk.
     * Code Review: DONE
     */
    private void logoutFromAllActiveSessionsIfNeeded(UserEntity userEntity, UserType userType) {
        boolean shouldLogoutAllSessions = UserType.STAFF.equals(userType) ? staffConfig.isLogoutAllSessionsOnNewLogin() : patientConfig.isLogoutAllSessionsOnNewLogin();
        if (!shouldLogoutAllSessions) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (UserType.STAFF.equals(userType)) {
            StaffEntity staff = (StaffEntity) userEntity;
            sessionRepo.bulkDeactivateActiveSessions(UserType.STAFF, staff.getStaffId(), null, now, LogoutReason.LOGGED_IN_ELSEWHERE);
        } else {
            PatientEntity patient = (PatientEntity) userEntity;
            sessionRepo.bulkDeactivateActiveSessions(UserType.PATIENT, null, patient.getPatientId(), now, LogoutReason.LOGGED_IN_ELSEWHERE);
        }
    }
    //#endregion


    //#region Create Token Login Session

    /**
     * Creates a login session for token-based authentication (one-time use tokens).
     * Does NOT expire existing sessions since tokens are typically single-use.
     * Code Review: DONE
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public LoginRes createTokenLoginSession(
            @NotNull UserEntity userEntity,
            RoleEntity roleEntity,
            @NotBlank String identifier,
            @NotNull RequestMetadata requestMetadata
    ) {
        UserType userType = userEntity.getUserType();
        LocalDateTime now = LocalDateTime.now();

        // Compute ExpiresAt based on user type specific TTL configuration
        Duration expiryTtl = UserType.STAFF.equals(userType) ? staffConfig.getSessionTtl() : patientConfig.getSessionTtl();
        LocalDateTime expiresAt = now.plus(expiryTtl);

        // Create new login session
        LoginSessionEntity session = new LoginSessionEntity();
        session.setUserType(userType);
        session.setIdentifier(identifier);

        if (UserType.STAFF.equals(userType)) {
            StaffEntity staff = (StaffEntity) userEntity;
            session.setStaffId(staff.getStaffId());
            session.setPatientId(null);
        } else {
            PatientEntity patient = (PatientEntity) userEntity;
            session.setStaffId(null);
            session.setPatientId(patient.getPatientId());
        }

        session.setSecretKey(uidService.generateUID());
        session.setLoginAt(now);
        session.setExpiresAt(expiresAt);
        session.setIpAddress(requestMetadata.getIpAddress());
        session.setUserAgent(requestMetadata.getUserAgent());

        session = sessionRepo.save(session);
        log.info("Token login session created: userType={}, sessionId={}", userType, session.getSessionId());

        return authDtoBuilder.buildLoginRes(userEntity, roleEntity, session);
    }
    //#endregion


    //#region Create Login Session for Account Setup Completion
    public LoginRes createLoginSessionForAccountSetupCompletion(
            @NotNull UserType userType,
            @NotBlank String userId,
            @NotNull RequestMetadata requestMetadata
    ) {
        UserEntity userEntity;
        RoleEntity roleEntity = null;
        if (UserType.STAFF.equals(userType)) {
            userEntity = staffRepo.findById(Long.parseLong(userId)).orElseThrow();
            roleEntity = roleRepo.findByFacilityIdAndRoleId(userEntity.getFacilityId(), ((StaffEntity) userEntity).getRoleId()).orElse(null);
        } else if (UserType.PATIENT.equals(userType)) {
            userEntity = patientRepo.findById(userId).orElseThrow();
        } else {
            throw new IllegalArgumentException("Unsupported user type: " + userType);
        }
        return createTokenLoginSession(userEntity, roleEntity, userEntity.getEmail(), requestMetadata);
    }
    //#endregion


    //#region Expire Login Session

    /**
     * Expires the given login session. Silently ignores if session not found, already inactive, or expired.
     * Code Review: DONE
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void expireLoginSession(@NotNull Long sessionId) {
        LoginSessionEntity session = sessionRepo.findById(sessionId).orElse(null);
        if (session == null) {
            log.debug("Session not found, ignoring: sessionId={}", sessionId);
            return;
        }

        // Skip if already logged out
        if (session.getLogoutAt() != null) {
            log.debug("Session already logged out, ignoring: sessionId={}", sessionId);
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // Skip if already inactive
        if (Boolean.FALSE.equals(session.getIsActive())) {
            log.debug("Session already inactive, ignoring: sessionId={}", sessionId);
            return;
        }

        // Skip if already expired
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            log.debug("Session already expired, ignoring: sessionId={}", sessionId);
            return;
        }

        // Deactivate the session
        session.setIsActive(false);
        session.setLogoutAt(now);
        session.setLogoutReason(LogoutReason.USER_LOGOUT);
        sessionRepo.save(session);

        log.debug("Session expired: sessionId={}", sessionId);
    }
    //#endregion


}