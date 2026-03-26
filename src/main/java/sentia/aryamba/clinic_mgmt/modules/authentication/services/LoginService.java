package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginReq;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Unified login service for both staff and patient authentication.
 * <p>
 * Routes to appropriate handler based on userType in request.
 * Supports email or phone identifiers only.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class LoginService {

    private final LoginHelper loginHelper;
    private final LoginDtoBuilder dtoBuilder;
    private final AppMessageSource ms;

    // ========================================
    // Public API
    // ========================================

    /**
     * Unified login for both staff and patients.
     *
     * @param metadata request metadata (IP, User-Agent)
     * @param req      login request with credentials and userType
     * @return LoginRes containing user details and auth token
     */
    @Transactional
    public LoginRes login(@Valid @NotNull RequestMetadata metadata, @NotNull @Valid LoginReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        if (UserType.STAFF.equals(req.getUserType())) {
            return handleStaffLogin(metadata, req);
        } else if (UserType.PATIENT.equals(req.getUserType())) {
            return handlePatientLogin(metadata, req);
        }

        throw new IllegalArgumentException("Unsupported user type: " + req.getUserType());
    }

    /**
     * Ends the current session.
     *
     * @param details  access token details from JWT
     * @param userType type of user (STAFF or PATIENT)
     */
    @Transactional
    public void logout(AccessTokenDetails details, UserType userType) {
        loginHelper.logoutSession(details, userType);
        log.info("User logged out: type={}, userId={}", userType, details.getUserId());
    }

    // ========================================
    // Private Handlers
    // ========================================

    /**
     * Handles staff-specific login flow.
     */
    private LoginRes handleStaffLogin(RequestMetadata metadata, LoginReq req) {
        IdentifierType identifierType = loginHelper.getIdentifierType(req.getIdentifier());

        StaffEntity staff = loginHelper.findStaffByIdentifier(req.getFacilityId(), req.getIdentifier())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.invalid_credentials_detail, identifierType.name().toLowerCase())
                ));

        RoleEntity role = loginHelper.validateStaffActive(staff);
        loginHelper.validatePassword(req.getPassword(), staff.getPasswordHash(), identifierType);

        var session = loginHelper.createStaffSession(metadata, req.getIdentifier(), staff);
        LoginRes response = dtoBuilder.buildLoginRes(staff, role, session);

        log.info("Staff login successful: staffId={}, facilityId={}", staff.getStaffId(), req.getFacilityId());
        return response;
    }

    /**
     * Handles patient-specific login flow.
     */
    private LoginRes handlePatientLogin(RequestMetadata metadata, LoginReq req) {
        IdentifierType identifierType = loginHelper.getIdentifierType(req.getIdentifier());

        PatientEntity patient = loginHelper.findPatientByIdentifier(req.getFacilityId(), req.getIdentifier())
                .orElseThrow(() -> HttpException.unauthorized(
                        ms.get(MIdentityAccess.login_failed_title),
                        ms.get(MIdentityAccess.invalid_credentials_detail, identifierType.name().toLowerCase())
                ));

        loginHelper.validatePatientActive(patient);
        loginHelper.validatePassword(req.getPassword(), patient.getPasswordHash(), identifierType);

        var session = loginHelper.createPatientSession(metadata, req.getIdentifier(), patient);
        LoginRes response = dtoBuilder.buildLoginRes(patient, session);

        log.info("Patient login successful: patientId={}, facilityId={}", patient.getPatientId(), req.getFacilityId());
        return response;
    }
}
