package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Optional;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class PatientAuthService {

    private final PatientRepo patientRepo;
    private final AuthTokenService authTokenService;
    private final SessionUserService sessionUserService;
    private final AuthHelper authHelper;
    private final PatientConfig patientConfig;
    private final AppMessageSource ms;

    /**
     * Handles patient sign-in, optionally logs out all prior sessions,
     * creates a new session, and returns token + user snapshot.
     *
     * @param metadata request metadata (IP, User-Agent)
     * @param req      the login request containing credentials
     */
    @Transactional
    public PatientLoginRes login(RequestMetadata metadata, @NotNull @Valid PatientLoginReq req) {
        // Trim all string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Determine identifier type for error messages
        String identifierType = getIdentifierType(req.getIdentifier());

        // Find patient by identifier (email or phone) scoped to facility
        PatientEntity patient = findPatient(req.getFacilityId(), req.getIdentifier())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.invalid_credentials_detail, identifierType)
                ));

        // Ensure patient account is active
        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }

        // Verify password (checks master password if enabled, then stored hash)
        if (!authHelper.isPasswordValid(req.getPassword(), patient.getPasswordHash())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.invalid_credentials_detail, identifierType)
            );
        }

        // Optionally log out all previous active sessions
        if (patientConfig.isLogoutAllSessionsOnNewLogin()) {
            authHelper.logoutAllActiveSessionsForUser(UserType.PATIENT, 0L,patient.getPatientId());
        }

        // Create and persist a new login session
        LoginSessionEntity session = createSession(metadata, req, patient);

        // Generate a bearer access token bound to the session
        AuthToken token = authTokenService.generateTokenForPatient(patient, session);

        // Build a lightweight session user
        PatientSessionUser sessionUser = sessionUserService.buildPatientSessionUser(patient);

        // Assemble and return the login response
        PatientLoginRes res = new PatientLoginRes();
        res.setUser(sessionUser);
        res.setAuthToken(token);
        return res;
    }

    /**
     * Ends the current session using the token details.
     */
    @Transactional
    public void logout(AccessTokenDetails details) {
        LoginSessionEntity session = authHelper.getActiveSessionOrThrow(details, UserType.PATIENT);
        authHelper.persistLogout(session, LogoutReason.USER_LOGOUT);
    }

    /**
     * Returns the current session's user snapshot from token details.
     */
    @Transactional(readOnly = true)
    public PatientSessionUser getSessionDetails(AccessTokenDetails details) {
        // Fetch session from token details
        LoginSessionEntity session = authHelper.getActiveSessionOrThrow(details, UserType.PATIENT);

        // Fetch patient and ensure active
        PatientEntity patient = patientRepo.findById(session.getPatientId())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.user_not_found_detail)
                ));

        if (Boolean.FALSE.equals(patient.getIsActive())) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        }

        // Return a lightweight session user snapshot
        return sessionUserService.buildPatientSessionUser(patient);
    }

    /**
     * Checks if a patient exists with the given identifier within a facility.
     */
    @Transactional(readOnly = true)
    public boolean doesIdentifierExist(Long facilityId, String identifier) {
        return findPatient(facilityId, identifier).isPresent();
    }

    /**
     * Checks if a patient exists with the given identifier and returns
     * both existence status and account setup completion status.
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public AuthPreflightRes authPreflight(Long facilityId, String identifier) {
        Optional<PatientEntity> patientOpt = findPatient(facilityId, identifier);
        boolean accountExists = patientOpt.isPresent();
        boolean accountSetupCompleted = patientOpt
                .map(patient -> Boolean.TRUE.equals(patient.getAccountSetupCompleted()))
                .orElse(false);
        return new AuthPreflightRes(accountExists, accountSetupCompleted);
    }

    // ========================================
    // Private Helper Methods
    // ========================================

    /**
     * Looks up patient by email or phone scoped to facility.
     */
    private Optional<PatientEntity> findPatient(Long facilityId, String identifier) {
        String id = StringUtils.trimToEmpty(identifier);

        if (IdentifierUtil.looksLikeEmail(id)) {
            return patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }

        // Try to find by phone if it looks like a phone number
        if (IdentifierUtil.looksLikePhone(id)) {
            return patientRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }

        // Fallback: try email first, then phone
        Optional<PatientEntity> byEmail = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        if (byEmail.isPresent()) {
            return byEmail;
        }
        return patientRepo.findFirstByFacilityIdAndPhone(facilityId, id);
    }

    /**
     * Determines the type of identifier for error messaging.
     * @return "email" or "phone" based on identifier format
     */
    private String getIdentifierType(String identifier) {
        String id = StringUtils.trimToEmpty(identifier);
        if (IdentifierUtil.looksLikeEmail(id)) {
            return "email";
        }
        // Default to phone for patients (they don't have usernames)
        return "phone";
    }

    /**
     * Creates a new session row for the patient.
     * Uses AuthHelper for common session fields (secretKey, timestamps, IP, User-Agent).
     *
     * @param metadata request metadata
     * @param req      the login request
     * @param patient the patient entity
     */
    private LoginSessionEntity createSession(RequestMetadata metadata, PatientLoginReq req, PatientEntity patient) {
        // Create base session with common fields
        LoginSessionEntity session = authHelper.createBaseSession(metadata, patientConfig.getSessionTtl());

        // Set patient-specific fields
        session.setUserType(UserType.PATIENT);
        session.setStaffId(null);
        session.setPatientId(patient.getPatientId());
        session.setIdentifier(req.getIdentifier());

        return authHelper.saveSession(session);
    }
}
