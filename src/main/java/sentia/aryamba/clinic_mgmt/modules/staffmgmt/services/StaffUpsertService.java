package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordEntity;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordHelper;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordRepo;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenNotificationService;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

/**
 * Service for creating and updating staff members.
 * Handles both regular staff and doctors with their specialized information.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class StaffUpsertService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffAccessService staffAccessService;
    private final StaffDetailsHelper staffDetailsHelper;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final PasswordService passwordService;
    private final RoleHelperService roleHelperService;
    private final StaffHelperService staffHelperService;
    private final UserPasswordHelper userPasswordHelper;
    private final UserPasswordRepo userPasswordRepo;
    private final AccountSetupHelper accountSetupHelper;
    private final UserTokenService userTokenService;
    private final UserTokenNotificationService userTokenNotificationService;
    private final IDAConfigHelper idaConfigHelper;

    private final NotificationMessageHandler notificationMessageHandler;

    //#region Create Staff

    /**
     * Creates a new staff member with the provided information.
     * If the role is a doctor role, also creates a doctor entity.
     *
     * @param actor The current user performing the action
     * @param req   Staff creation request with all required information
     * @return Details of the created staff member
     * @throws HttpException if creation fails due to validation or database errors
     */
    @Transactional
    public StaffDetails createStaff(@NotNull CurrentStaff actor, @NotNull @Valid StaffUpsertReq req) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.STAFF_CREATE);

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Perform the create operation
        var resEither = doCreateStaff(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MStaffMgmt.create_staff_failed_title), resEither.getError());
        }

        // Return staff details
        StaffEntity staffEntity = resEither.getValue();

        // Create UserPassword token for account setup
        UserPasswordEntity savedToken = userPasswordHelper.createToken(UserType.STAFF, staffEntity.getFacilityId(), staffEntity.getStaffId(), null);
        userPasswordRepo.save(savedToken);

        // Create initial login token
        int tokenExpiryMinutes = idaConfigHelper.getInitAccountSetupTokenExpiryMinutes(actor.getFacilityId());
        UserTokenEntity userToken = userTokenService.createToken(UserType.STAFF, staffEntity.getFacilityId(), staffEntity.getStaffId(), null, tokenExpiryMinutes, false);

        // Send notification after transaction commits successfully
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                userTokenNotificationService.sendToStaff(staffEntity.getStaffId(), userToken);

                notificationMessageHandler.triggerNotification(staffEntity, NotificationUseCase.DoctorStaffRegistrationSuccess, staffEntity.getPhone(), staffEntity.getPhone()); // todo staff whatsapp no to be captured

            }
        });

        return staffDetailsHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
    }

    /**
     * Core logic for creating a staff member.
     */
    private ResEither<HttpError, StaffEntity> doCreateStaff(CurrentStaff actor, StaffUpsertReq req) {
        // Prepare context for the operation
        StaffUpsertContext ctx = new StaffUpsertContext();
        ctx.setUpdate(false);
        ctx.setActor(actor);

        // Check uniqueness of username, email, and phone
        HttpError dbUniquenessError = performUniquenessCheck(req, ctx);
        if (dbUniquenessError != null) {
            return ResEither.error(dbUniquenessError);
        }

        // Fetch active role and update context
        RoleEntity roleEntity = roleHelperService.findActiveInScopeByIdOrThrow(actor, req.getRoleId());
        ctx.setRoleEntity(roleEntity);

        // Create empty entities and update context
        StaffEntity staffEntity = new StaffEntity();
        DoctorEntity doctorEntity = null;
        if (roleEntity.getType().isDoctor()) {
            doctorEntity = new DoctorEntity();
        }
        ctx.setStaffEntity(staffEntity);
        ctx.setDoctorEntity(doctorEntity);

        // Prepare and persist entities
        staffEntity = prepareAndPersist(req, ctx);

        return ResEither.value(staffEntity);
    }

    //#endregion


    //#region Update Staff

    /**
     * Updates an existing staff member's information.
     * Staff can update their own information, or users with STAFF_EDIT permission can update others.
     *
     * @param actor The current user performing the action
     * @param req   Staff update request with modified information
     * @return Details of the updated staff member
     * @throws HttpException if update fails due to validation or database errors
     */
    @Transactional
    public StaffDetails updateStaff(@NotNull CurrentStaff actor, @NotNull @Valid StaffUpsertReq req) {
        // Check permissions if updating another staff member
        if (!actor.getId().equals(req.getStaffId())) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Perform the update operation
        var resEither = doUpdateStaff(actor, req);
        if (resEither.isError()) {
            HttpError error = resEither.getError();
            throw HttpException.fromError(ms.get(MStaffMgmt.update_staff_failed_title), error);
        }

        // Return updated staff details
        StaffEntity updatedStaffEntity = resEither.getValue();
        return staffDetailsHelper.buildStaffDetailsFromId(updatedStaffEntity.getStaffId());
    }

    /**
     * Core logic for updating a staff member.
     */
    private ResEither<HttpError, StaffEntity> doUpdateStaff(CurrentStaff actor, StaffUpsertReq req) {
        // Prepare context for the operation
        StaffUpsertContext ctx = new StaffUpsertContext();
        ctx.setUpdate(true);
        ctx.setStaffId(req.getStaffId());
        ctx.setActor(actor);

        // Fetch active staff entity
        StaffEntity staffEntity = staffHelperService.findActiveByIdInScopeOrThrow(actor, req.getStaffId());

        // Check uniqueness of username, email, and phone
        HttpError dbUniquenessError = performUniquenessCheck(req, ctx);
        if (dbUniquenessError != null) {
            return ResEither.error(dbUniquenessError);
        }

        // Fetch existing role
        RoleEntity roleEntity = roleHelperService.findInScopeByIdOrThrow(actor, staffEntity.getRoleId());

        // If current role is doctor, fetch doctor entity
        DoctorEntity doctorEntity = null;
        if (roleEntity.getType().isDoctor()) {
            doctorEntity = doctorRepo.findById(req.getStaffId()).orElse(null);
            if (doctorEntity == null) {
                throw new DataIntegrityException("Doctor entity not found for staffId: " + req.getStaffId() + " with doctor role id: " + roleEntity.getRoleId());
            }
        }

        // Update context with fetched entities
        ctx.setRoleEntity(roleEntity);
        ctx.setStaffEntity(staffEntity);
        ctx.setDoctorEntity(doctorEntity);

        // Clone entities for audit trail
        StaffEntity oldStaffEntity = staffEntity.clone();
        DoctorEntity oldDoctorEntity = doctorEntity != null ? doctorEntity.clone() : null;

        // Prepare and persist entities
        staffEntity = prepareAndPersist(req, ctx);

        // Audit staff changes
        auditHelperService.auditUpdates(staffEntity, oldStaffEntity, actor);

        // Audit doctor changes if applicable
        if (oldDoctorEntity != null && ctx.getDoctorEntity() != null) {
            auditHelperService.auditUpdates(ctx.getDoctorEntity(), oldDoctorEntity, actor);
        }

        log.info("Staff updated successfully: staffId={}, actorId={}", staffEntity.getStaffId(), actor.getId());

        return ResEither.value(staffEntity);
    }

    //#endregion


    //#region Update Doctor Profile

    /**
     * Updates doctor's profile with the provided information.
     * Staff can only update their own doctor profile or users with STAFF_EDIT permission can update others.
     *
     * @param actor   The current user performing the action
     * @param staffId The staff ID to update (null to update own profile)
     * @param req     Doctor profile update request
     * @return Updated doctor profile details
     * @throws HttpException if update fails
     */
    @Transactional
    public DoctorDetails updateDoctorProfile(@NotNull CurrentStaff actor, @NotNull Long staffId, @NotNull @Valid DoctorProfileUpdateReq req) {
        // Check permissions if updating another staff member
        if (!actor.getId().equals(staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch active staff entity to ensure it exists
        var staffEither = staffHelperService.findActiveEither(actor, staffId);
        if (staffEither.isError()) {
            throw failUpdateDoctorProfile(staffEither.getError());
        }
        var staffEntity = staffEither.getValue();

        // Fetch Doctor Entity
        var doctorEntity = staffHelperService.requireDoctorEntityDoctor(staffEntity);

        // Clone for Audit
        var oldDoctorEntity = doctorEntity.clone();

        // Update doctor profile fields
        doctorEntity.setQualification(req.getQualification());
        doctorEntity.setSpeciality(req.getSpeciality());
        doctorEntity.setRegistrationNo(req.getRegistrationNo());
        doctorEntity.setCareerStartDate(req.getCareerStartDate());
        doctorEntity.setYearsOfExperience(req.getCareerStartDate() != null ? DateFns.years(req.getCareerStartDate()) : null);
        doctorEntity.setDoctorProfileCompleted(true);
        doctorEntity.setUpdatedBy(actor.getId());
        doctorEntity = doctorRepo.save(doctorEntity);

        // Audit doctor changes
        auditHelperService.auditUpdates(doctorEntity, oldDoctorEntity, actor);

        // Build response
        return staffDetailsHelper.buildDoctorDetailsRawFromEntity(doctorEntity);
    }

    private HttpException failUpdateDoctorProfile(HttpError error) {
        throw HttpException.fromError(ms.get(MStaffMgmt.update_doctor_profile_failed_title), error);
    }
    //#endregion


    //#region Validations

    /**
     * Checks uniqueness of username, email, and phone within the facility.
     * For updates, excludes the current staff ID from the check.
     */
    private HttpError performUniquenessCheck(StaffUpsertReq req, StaffUpsertContext ctx) {
        CurrentStaff actor = ctx.getActor();

        // Check username uniqueness
        boolean usernameExists;
        if (!ctx.isUpdate()) {
            usernameExists = staffRepo.existsByFacilityIdAndUsernameIgnoreCase(actor.getFacilityId(), req.getUsername());
        } else {
            usernameExists = staffRepo.existsByFacilityIdAndUsernameIgnoreCaseAndStaffIdNot(actor.getFacilityId(), req.getUsername(), ctx.getStaffId());
        }
        if (usernameExists) {
            return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_username_conflict_details));
        }

        // Check email uniqueness
        boolean emailExists;
        if (!ctx.isUpdate()) {
            emailExists = staffRepo.existsByFacilityIdAndEmail(actor.getFacilityId(), req.getEmail());
        } else {
            emailExists = staffRepo.existsByFacilityIdAndEmailAndStaffIdNot(actor.getFacilityId(), req.getEmail(), ctx.getStaffId());
        }
        if (emailExists) {
            return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_email_conflict_details));
        }

        // Check phone uniqueness if provided
        if (req.getPhone() != null) {
            boolean phoneExists;
            if (!ctx.isUpdate()) {
                phoneExists = staffRepo.existsByFacilityIdAndPhone(actor.getFacilityId(), req.getPhone());
            } else {
                phoneExists = staffRepo.existsByFacilityIdAndPhoneAndStaffIdNot(actor.getFacilityId(), req.getPhone(), ctx.getStaffId());
            }
            if (phoneExists) {
                return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_phone_conflict_details));
            }
        }
        return null;
    }

    //#endregion


    //#region Helpers

    /**
     * Prepares staff and doctor entities with data from the request and persists them.
     * Handles both creation and update scenarios.
     */
    private StaffEntity prepareAndPersist(StaffUpsertReq req, StaffUpsertContext ctx) {
        // Extract context values
        CurrentStaff actor = ctx.getActor();
        StaffEntity staffEntity = ctx.getStaffEntity();
        RoleEntity roleEntity = ctx.getRoleEntity();
        DoctorEntity doctorEntity = ctx.getDoctorEntity();
        StaffUpsertReq.DoctorDetails doctorDetails = req.getDoctorDetails();

        // Initialize staff entity for creation
        if (!ctx.isUpdate()) {
            staffEntity.setFacilityId(actor.getFacilityId());
            staffEntity.setBranchId(actor.getBranchId());
            // TODO: Branch id is not assigned here and should be handled once branch feature is confirmed
            staffEntity.setRoleId(roleEntity.getRoleId());
            staffEntity.setIsActive(true);
            staffEntity.setCreatedBy(actor.getId());
        }
        staffEntity.setUpdatedBy(actor.getActorId());

        // Update basic staff information
        staffEntity.setFirstName(req.getFirstName());
        staffEntity.setLastName(req.getLastName());
        staffEntity.setUsername(req.getUsername());
        staffEntity.setEmail(req.getEmail());
        staffEntity.setPhone(req.getPhone());
        staffEntity.setGender(req.getGender());
        staffEntity.setShowProfilePicture(req.getShowProfilePicture());

        // Update password if provided
        if (req.getPassword() != null) {
            String hashedPassword = passwordService.encode(req.getPassword());
            staffEntity.setPasswordHash(hashedPassword);
        }

        // Persist staff entity
        staffEntity = staffRepo.save(staffEntity);

        // Handle doctor entity if role is doctor
        if (roleEntity.getType().isDoctor() && doctorEntity != null) {
            // Initialize doctor entity for creation
            if (!ctx.isUpdate()) {
                doctorEntity.setStaffId(staffEntity.getStaffId());
                doctorEntity.setCreatedBy(actor.getId());
            }
            doctorEntity.setUpdatedBy(actor.getId());

            // Update doctor-specific fields if provided
            if (doctorDetails != null) {
                if (StringUtils.isBlank(staffEntity.getSalutation())) {
                    staffEntity.setSalutation("Dr.");
                }
                staffEntity.setSalutation("Dr.");
                doctorEntity.setSpeciality(doctorDetails.getSpeciality());
                doctorEntity.setQualification(doctorDetails.getQualification());
                doctorEntity.setRegistrationNo(doctorDetails.getRegistrationNo());
                doctorEntity.setCareerStartDate(doctorDetails.getCareerStartDate());

                // Calculate years of experience from career start date
                Integer years = doctorDetails.getCareerStartDate() != null ? DateFns.years(doctorDetails.getCareerStartDate()) : null;
                doctorEntity.setYearsOfExperience(years);
            }

            // Compute doctor professional details completion status
            boolean professionalDetailsCompleted = accountSetupHelper.computeDoctorProfileSetupStatusBasedOnValues(doctorEntity);
            // If the status is completed, and it is different from previous, set completed flag
            if (professionalDetailsCompleted && !Boolean.TRUE.equals(doctorEntity.getDoctorProfileCompleted())) {
                doctorEntity.setDoctorProfileCompleted(true);
                doctorEntity.setDoctorProfileSetupSkippedAt(null);
            }

            // Persist doctor entity
            doctorEntity = doctorRepo.save(doctorEntity);

            // Update context with persisted doctor entity
            ctx.setDoctorEntity(doctorEntity);
        }

        return staffEntity;
    }

    //#endregion
}