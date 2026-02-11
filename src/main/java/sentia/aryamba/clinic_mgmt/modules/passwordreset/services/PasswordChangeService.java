package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Service for managing password operations for both staff and patients.
 * Handles password changes with proper validation and security checks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class PasswordChangeService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final PasswordService passwordService;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final AppMessageSource ms;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;

    //#region Change Password

    /**
     * Changes a user's password (staff or patient).
     * Users can change their own password (requires current password if password exists).
     * Admins with STAFF_EDIT permission can change other staff passwords (current password not required).
     * If no password exists (passwordHash is null), current password is not required.
     *
     * @param actor    The current user performing the action
     * @param userType The type of user whose password is being changed (STAFF or PATIENT)
     * @param userId   The ID of the user whose password is being changed
     * @param req      Password change request with current and new password
     * @throws HttpException if validation fails or current password is incorrect
     */
    @Transactional
    public void changePassword(@NotNull CurrentActor actor, @NotNull UserType userType, @NotNull Long userId, @NotNull @Valid ChangePasswordReq req) {
        // Determine if this is a self-password change
        boolean isSelfChange = Objects.equals(actor.getId(), userId) && actor.getType().equals(userType);

        // Check permissions if staff changing another staff member's password
        if (actor instanceof CurrentStaff && userType.isStaff() && !isSelfChange) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.STAFF_EDIT);
        }

        UserEntity userEntity;
        Object oldEntity;

        // Fetch user entity based on user type
        if (userType.isStaff()) {
            var staffEither = staffHelperService.findActiveEither(actor, userId);
            if (staffEither.isError()) {
                throw failPasswordChange(staffEither.getError());
            }
            StaffEntity staff = staffEither.getValue();
            oldEntity = staff.clone();
            userEntity = staff;
        } else {
            var patientEither = patientHelperService.findActiveEither(actor, userId.toString());
            if (patientEither.isError()) {
                throw failPasswordChange(patientEither.getError());
            }
            PatientEntity patient = patientEither.getValue();
            oldEntity = patient.clone();
            userEntity = patient;
        }

        // Check if password hash exists
        boolean hasExistingPassword = !StringUtils.isBlank(userEntity.getPasswordHash());

        // For self-password change with existing password, verify current password
        if (isSelfChange && hasExistingPassword) {
            // Verify current password is provided
            if (StringUtils.isBlank(req.getCurrentPassword())) {
                throw failPasswordChange(HttpError.badRequest(ms.get(MError.field_required, "currentPassword")));
            }

            // Verify current password matches
            boolean matches = passwordService.matches(req.getCurrentPassword(), userEntity.getPasswordHash());
            if (!matches) {
                throw failPasswordChange(HttpError.unauthorized(ms.get(MStaffMgmt.change_password_current_password_incorrect_details)));
            }
        }
        // For admin changing another user's password, current password is not required
        // For users with no existing password (passwordHash is null), current password is not required

        // Update password hash and init password changed flag
        userEntity.setPasswordHash(passwordService.encode(req.getNewPassword()));

        // Mark initial password as changed if this is the first password change
        if (Boolean.FALSE.equals(userEntity.getInitPasswordChanged())) {
            userEntity.setInitPasswordChanged(Boolean.TRUE);
        }

        // Persist changes based on user type
        if (userType.isStaff()) {
            assert userEntity instanceof StaffEntity;
            StaffEntity staff = (StaffEntity) userEntity;
            staff.setUpdatedBy(actor.getActorId());;
            staff.setUpdatedAt(LocalDateTime.now());
            staffRepo.saveAndFlush(staff);
            auditHelperService.auditUpdates(staff, (StaffEntity) oldEntity, actor);
        } else {
            assert userEntity instanceof PatientEntity;
            PatientEntity patient = (PatientEntity) userEntity;
            patient.setUpdatedAt(LocalDateTime.now());
            patientRepo.saveAndFlush(patient);
            auditHelperService.auditUpdates(patient, (PatientEntity) oldEntity, actor);
        }

        log.info("Password changed successfully: userId={}, userType={}, isSelfChange={}, hadExistingPassword={}, actorId={}, actorType={}", userId, userType.getValue(), isSelfChange, hasExistingPassword, actor.getId(), actor.getType().getValue());
    }

    private HttpException failPasswordChange(HttpError error) {
        return HttpException.fromError(ms.get(MStaffMgmt.change_password_failed_title), error);
    }



    /**
     * Changes a user's password (staff or patient).
     * Users can change their own password (requires current password if password exists).
     * Admins with STAFF_EDIT permission can change other staff passwords (current password not required).
     * If no password exists (passwordHash is null), current password is not required.
     *
     * @param actor    The current user performing the action
     * @param userType The type of user whose password is being changed (STAFF or PATIENT)
     * @param userId   The ID of the user whose password is being changed
     * @param req      Password change request with current and new password
     * @throws HttpException if validation fails or current password is incorrect
     */
    @Transactional
    public void changePasswordForPatient(@NotNull CurrentActor actor, @NotNull UserType userType, @NotNull String userId, @NotNull @Valid ChangePasswordReq req) {
        // Determine if this is a self-password change
        boolean isSelfChange = Objects.equals(actor.getId(), userId) && actor.getType().equals(userType);

        // Check permissions if staff changing another staff member's password
        if (actor instanceof CurrentStaff && userType.isStaff() && !isSelfChange) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.STAFF_EDIT);
        }

        UserEntity userEntity;
        Object oldEntity;

       /* // Fetch user entity based on user type
        if (userType.isStaff()) {
            var staffEither = staffHelperService.findActiveEither(actor, userId);
            if (staffEither.isError()) {
                throw failPasswordChange(staffEither.getError());
            }
            StaffEntity staff = staffEither.getValue();
            oldEntity = staff.clone();
            userEntity = staff;
        } else {*/
            var patientEither = patientHelperService.findActiveEither(actor, userId.toString());
            if (patientEither.isError()) {
                throw failPasswordChange(patientEither.getError());
            }
            PatientEntity patient = patientEither.getValue();
            oldEntity = patient.clone();
            userEntity = patient;
//        }

        // Check if password hash exists
        boolean hasExistingPassword = !StringUtils.isBlank(userEntity.getPasswordHash());

        // For self-password change with existing password, verify current password
        if (isSelfChange && hasExistingPassword) {
            // Verify current password is provided
            if (StringUtils.isBlank(req.getCurrentPassword())) {
                throw failPasswordChange(HttpError.badRequest(ms.get(MError.field_required, "currentPassword")));
            }

            // Verify current password matches
            boolean matches = passwordService.matches(req.getCurrentPassword(), userEntity.getPasswordHash());
            if (!matches) {
                throw failPasswordChange(HttpError.unauthorized(ms.get(MStaffMgmt.change_password_current_password_incorrect_details)));
            }
        }
        // For admin changing another user's password, current password is not required
        // For users with no existing password (passwordHash is null), current password is not required

        // Update password hash and init password changed flag
        userEntity.setPasswordHash(passwordService.encode(req.getNewPassword()));

        // Mark initial password as changed if this is the first password change
        if (Boolean.FALSE.equals(userEntity.getInitPasswordChanged())) {
            userEntity.setInitPasswordChanged(Boolean.TRUE);
        }

        // Persist changes based on user type
        if (userType.isStaff()) {
            assert userEntity instanceof StaffEntity;
            StaffEntity staff = (StaffEntity) userEntity;
            staff.setUpdatedBy(actor.getActorId());;
            staff.setUpdatedAt(LocalDateTime.now());
            staffRepo.saveAndFlush(staff);
            auditHelperService.auditUpdates(staff, (StaffEntity) oldEntity, actor);
        } else {
            assert userEntity instanceof PatientEntity;
            PatientEntity newPatient = (PatientEntity) userEntity;
            newPatient.setUpdatedAt(LocalDateTime.now());
            patientRepo.saveAndFlush(newPatient);
            auditHelperService.auditUpdates(newPatient, (PatientEntity) oldEntity, actor);
        }

        log.info("Password changed successfully: userId={}, userType={}, isSelfChange={}, hadExistingPassword={}, actorId={}, actorType={}", userId, userType.getValue(), isSelfChange, hasExistingPassword, actor.getId(), actor.getType().getValue());
    }

    //#endregion
}