package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

/**
 * Helper service for common authentication operations.
 * <p>
 * Provides user lookup, validation, password verification, session creation and logout.
 * Only email and phone identifiers are supported.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class LoginHelper {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final RoleRepo roleRepo;
    private final AuthHelper authHelper;
    private final StaffConfig staffConfig;
    private final PatientConfig patientConfig;
    private final AppMessageSource ms;

    // ========================================
    // User Lookup
    // ========================================

    /**
     * Finds a staff member by email or phone within facility.
     *
     * @param facilityId the facility ID to scope the search
     * @param identifier the identifier (email or phone)
     * @return Optional containing the StaffEntity if found
     */
    @Transactional(readOnly = true)
    public Optional<StaffEntity> findStaffByIdentifier(Long facilityId, String identifier) {
        String id = StringUtils.trimToEmpty(identifier);

        if (IdentifierUtil.looksLikeEmail(id)) {
            return staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }

        if (IdentifierUtil.looksLikePhone(id)) {
            return staffRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }

        // Fallback: try email first, then phone for ambiguous identifiers
        Optional<StaffEntity> byEmail = staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        if (byEmail.isPresent()) {
            return byEmail;
        }
        return staffRepo.findFirstByFacilityIdAndPhone(facilityId, id);
    }

    /**
     * Finds a patient by email or phone within facility.
     *
     * @param facilityId the facility ID to scope the search
     * @param identifier the identifier (email or phone)
     * @return Optional containing the PatientEntity if found
     */
    @Transactional(readOnly = true)
    public Optional<PatientEntity> findPatientByIdentifier(Long facilityId, String identifier) {
        String id = StringUtils.trimToEmpty(identifier);

        if (IdentifierUtil.looksLikeEmail(id)) {
            return patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }

        if (IdentifierUtil.looksLikePhone(id)) {
            return patientRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }

        // Fallback: try email first, then phone for ambiguous identifiers
        Optional<PatientEntity> byEmail = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        if (byEmail.isPresent()) {
            return byEmail;
        }
        return patientRepo.findFirstByFacilityIdAndPhone(facilityId, id);
    }

    // ========================================
    // Validation
    // ========================================

    /**
     * Validates staff account and role are active.
     *
     * @param staff the staff entity to validate
     * @return the RoleEntity if validation passes
     * @throws HttpException if staff or role is inactive
     * @throws DataIntegrityException if role is not found
     */
    public RoleEntity validateStaffActive(@NotNull StaffEntity staff) {
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }

        RoleEntity role = roleRepo.findById(staff.getRoleId())
                .orElseThrow(() -> new DataIntegrityException(
                        "Role id " + staff.getRoleId() + " assigned to staff id " +
                                staff.getStaffId() + " not found"
                ));

        if (Boolean.FALSE.equals(role.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.role_inactive_detail)
            );
        }

        return role;
    }

    /**
     * Validates patient account is active.
     *
     * @param patient the patient entity to validate
     * @throws HttpException if patient is inactive
     */
    public void validatePatientActive(@NotNull PatientEntity patient) {
        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }
    }

    /**
     * Validates password against stored hash or master password.
     *
     * @param rawPassword     the raw password from request
     * @param storedHash      the stored password hash
     * @param identifierType  the type of identifier for error messages
     * @throws HttpException if password is invalid
     */
    public void validatePassword(String rawPassword, String storedHash, IdentifierType identifierType) {
        if (!authHelper.isPasswordValid(rawPassword, storedHash)) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.invalid_credentials_detail, identifierType.name().toLowerCase())
            );
        }
    }

    // ========================================
    // Session Management
    // ========================================

    /**
     * Creates a login session for staff member.
     *
     * @param metadata   request metadata (IP, User-Agent)
     * @param identifier the identifier used for login
     * @param staff      the staff entity
     * @return the created LoginSessionEntity
     */
    @Transactional
    public LoginSessionEntity createStaffSession(RequestMetadata metadata, String identifier, StaffEntity staff) {
        if (staffConfig.isLogoutAllSessionsOnNewLogin()) {
            authHelper.logoutAllActiveSessionsForUser(UserType.STAFF, staff.getStaffId(), null);
        }

        LoginSessionEntity session = authHelper.createBaseSession(metadata, staffConfig.getSessionTtl());
        session.setUserType(UserType.STAFF);
        session.setStaffId(staff.getStaffId());
        session.setPatientId(null);
        session.setIdentifier(identifier);

        return authHelper.saveSession(session);
    }

    /**
     * Creates a login session for patient.
     *
     * @param metadata   request metadata (IP, User-Agent)
     * @param identifier the identifier used for login
     * @param patient    the patient entity
     * @return the created LoginSessionEntity
     */
    @Transactional
    public LoginSessionEntity createPatientSession(RequestMetadata metadata, String identifier, PatientEntity patient) {
        if (patientConfig.isLogoutAllSessionsOnNewLogin()) {
            authHelper.logoutAllActiveSessionsForUser(UserType.PATIENT, 0L, patient.getPatientId());
        }

        LoginSessionEntity session = authHelper.createBaseSession(metadata, patientConfig.getSessionTtl());
        session.setUserType(UserType.PATIENT);
        session.setStaffId(null);
        session.setPatientId(patient.getPatientId());
        session.setIdentifier(identifier);

        return authHelper.saveSession(session);
    }

    /**
     * Logs out the session for the given token details.
     *
     * @param details  the access token details from JWT
     * @param userType the type of user (STAFF or PATIENT)
     */
    @Transactional
    public void logoutSession(AccessTokenDetails details, UserType userType) {
        LoginSessionEntity session = authHelper.getActiveSessionOrThrow(details, userType);
        authHelper.persistLogout(session, sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason.USER_LOGOUT);
    }

    /**
     * Retrieves active session for the given token details.
     *
     * @param details  the access token details from JWT
     * @param userType the type of user (STAFF or PATIENT)
     * @return the active LoginSessionEntity
     */
    public LoginSessionEntity getActiveSession(AccessTokenDetails details, UserType userType) {
        return authHelper.getActiveSessionOrThrow(details, userType);
    }

    // ========================================
    // Utility
    // ========================================

    /**
     * Determines identifier type for error messages.
     * Uses IdentifierUtil to detect type. Defaults to PHONE if ambiguous.
     *
     * @param identifier the identifier to classify
     * @return the IdentifierType (EMAIL or PHONE)
     */
    public IdentifierType getIdentifierType(String identifier) {
        IdentifierType type = IdentifierUtil.getIdentifierType(identifier);
        return type != null ? type : IdentifierType.PHONE;
    }
}
