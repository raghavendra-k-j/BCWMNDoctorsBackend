package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.authentication.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Unified login service for both staff and patient authentication.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class LoginService {

    private final AuthHelperService authHelperService;
    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final PatientRepo patientRepo;
    private final AuthDtoBuilder authDtoBuilder;

    //#region Auth Preflight

    /**
     * Performs auth preflight check.
     * Checks if an account exists and returns account status information.
     *
     * @return null if account not found, AuthPreflightRes with status if account exists
     */
    @Transactional(readOnly = true)
    public AuthPreflightRes preflight(@NotNull Long facilityId, @NotNull UserType userType, @NotNull String identifier) {
        try {
            ActiveUserRes activeUserRes = authHelperService.findActiveUserByIdentifierAndType(facilityId, userType, identifier);
            return new AuthPreflightRes(Boolean.TRUE.equals(activeUserRes.getUserEntity().getAccountSetupCompleted()), true);
        } catch (AccountNotFoundException e) {
            return null;
        } catch (AccountInactiveException e) {
            return new AuthPreflightRes(Boolean.TRUE.equals(e.getUserEntity().getAccountSetupCompleted()), false);
        } catch (AccountRoleInactiveException e) {
            return new AuthPreflightRes(Boolean.TRUE.equals(e.getUserEntity().getAccountSetupCompleted()), false);
        }
    }
    //#endregion

    //#region Login

    /**
     * Unified login for both staff and patients.
     *
     * @param req             login request with credentials and userType
     * @param requestMetadata request metadata (IP, User-Agent)
     * @return LoginRes containing user details and auth token
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LoginRes login(
            @NotNull @Valid RequestMetadata requestMetadata,
            @NotNull @Valid LoginReq req
    ) throws AuthException {
        // Trim all string
        StringTrimmer.trimAllStringsToNull(req);
        StringTrimmer.trimAllStringsToNull(requestMetadata);

        // Find active user by identifier and type
        ActiveUserRes activeUserRes = authHelperService.findActiveUserByIdentifierAndType(req.getFacilityId(), req.getUserType(), req.getIdentifier());

        UserEntity userEntity = activeUserRes.getUserEntity();

        // Validate password
        String planPassword = req.getPassword();
        String hashedPassword = userEntity.getPasswordHash();
        boolean isMatch = authHelperService.isPasswordMatch(planPassword, hashedPassword);
        if (!isMatch) {
            throw new AccountIncorrectPasswordException();
        }

        // Create auth token and session
        return authHelperService.createLoginSession(userEntity, activeUserRes.getRoleEntity(), req.getIdentifier(), requestMetadata);
    }
    //#endregion

    //#region Logout

    /**
     * Ends the current session.
     **/
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logout(@NotNull Long sessionId) {
        authHelperService.expireLoginSession(sessionId);
        log.debug("User logged out: sessionId={}", sessionId);
    }
    //#endregion

    //#region Me

    /**
     * Gets the current session user details.
     *
     * @return SessionUser containing user details
     */
    @Transactional(readOnly = true)
    public SessionUser getCurrentUser(@NotNull CurrentActor currentActor) {
        UserType userType = currentActor.getType();
        String userId = currentActor.getActorId();
        if (UserType.STAFF.equals(userType)) {
            Long staffId = Long.parseLong(userId);
            StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
            RoleEntity role = roleRepo.findByFacilityIdAndRoleId(staff.getFacilityId(), staff.getRoleId()).orElseThrow();
            return authDtoBuilder.buildStaffSessionUser(staff, role);
        } else if (UserType.PATIENT.equals(userType)) {
            PatientEntity patient = patientRepo.findById(userId).orElseThrow();
            return authDtoBuilder.buildPatientSessionUser(patient);
        } else {
            throw new IllegalArgumentException("Unsupported user type: " + userType);
        }
    }
    //#endregion
}
