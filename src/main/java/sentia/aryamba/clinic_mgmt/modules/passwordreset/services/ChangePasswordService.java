package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

/**
 * Service for handling password changes for authenticated users (Staff and Patients).
 */
@Service
@RequiredArgsConstructor
@Validated
public class ChangePasswordService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final PasswordService passwordService;
    private final AppMessageSource ms;

    /**
     * Changes password for an authenticated staff member.
     *
     * @param currentStaff The current logged-in staff
     * @param req          The change password request containing current and new password
     */
    @Transactional
    public void changePasswordForStaff(@NotNull CurrentStaff currentStaff, @Valid ChangePasswordReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        var result = staffHelperService.findActiveSelfEither(currentStaff.getFacilityId(), currentStaff.getId());
        if (result.isError()) {
            throw HttpException.fromError(ms.get(MIdentityAccess.change_password_failed_title), result.getError());
        }

        StaffEntity staff = result.getValue();
        changePassword(staff, req);
        staffRepo.save(staff);
    }

    /**
     * Changes password for an authenticated patient.
     *
     * @param currentPatient The current logged-in patient
     * @param req            The change password request containing current and new password
     */
    @Transactional
    public void changePasswordForPatient(@NotNull CurrentPatient currentPatient, @Valid ChangePasswordReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        var result = patientHelperService.findActiveSelfEither(currentPatient.getFacilityId(), currentPatient.getActorId());
        if (result.isError()) {
            throw HttpException.fromError(result.getError());
        }
        PatientEntity patient = result.getValue();
        changePassword(patient, req);
        patientRepo.save(patient);
    }

    /**
     * Common password change logic for both staff and patients.
     */
    private void changePassword(UserEntity user, ChangePasswordReq req) {
        String currentPasswordHash = user.getPasswordHash();
        boolean isFirstTimeLogin = !Boolean.TRUE.equals(user.getInitPasswordChanged());

        // If not first time login, verify current password is provided and matches
        if (!isFirstTimeLogin) {
            if (req.getCurrentPassword() == null) {
                throw failChange(HttpError.badRequest(ms.get(MIdentityAccess.change_password_incorrect_current_detail)));
            }
            if (!passwordService.matches(req.getCurrentPassword(), currentPasswordHash)) {
                throw failChange(HttpError.badRequest(ms.get(MIdentityAccess.change_password_incorrect_current_detail)));
            }
        }

        // Check if new password is same as current (only if they have a current password)
        if (StringUtils.isNotBlank(currentPasswordHash) && passwordService.matches(req.getNewPassword(), currentPasswordHash)) {
            throw failChange(HttpError.badRequest(ms.get(MIdentityAccess.change_password_same_as_current_detail)));
        }

        // Hash and set new password
        String newPasswordHash = passwordService.encode(req.getNewPassword());
        user.setPasswordHash(newPasswordHash);

        // Set initPasswordChanged to true if not already
        if (!Boolean.TRUE.equals(user.getInitPasswordChanged())) {
            user.setInitPasswordChanged(Boolean.TRUE);
        }

        //TODO: Send Notification about password change
    }

    private HttpException failChange(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.change_password_failed_title), error);
    }
}
