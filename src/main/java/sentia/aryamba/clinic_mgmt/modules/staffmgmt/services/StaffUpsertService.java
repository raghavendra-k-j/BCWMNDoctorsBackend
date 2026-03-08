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
import sentia.aryamba.clinic_mgmt.core.utils.AppStrFormatter;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupHelper;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedStaffDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.notification.constants.NotificationUseCases;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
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
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenNotificationService;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

/**
 * Service for creating and updating staff members.
 * Handles both regular staff and doctors with their specialized information.
 * Code Review: COMPLETED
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
    private final AccountSetupHelper accountSetupHelper;
    private final UserTokenService userTokenService;
    private final UserTokenNotificationService userTokenNotificationService;
    private final IDAConfigHelper idaConfigHelper;
    private final NotificationMessageHandler notificationMessageHandler;
    private final NotificationDtoHelper notificationDtoHelper;
    private final AppStrFormatter appStrFormatter;
    private final AppLinkService appLinkService;
    private final NotificationSender notificationSender;


    //#region Public API - Create

    /**
     * Creates a new staff member with the provided information.
     * If the role is a doctor role, also creates a doctor entity.
     *
     * @param actor The current user performing the action
     * @param req   Staff creation request with all required information
     * @return Details of the created staff member
     * @throws HttpException if creation fails due to validation or database errors
     *                       Code Review: COMPLETED
     */
    @Transactional
    public StaffDetails createStaff(@NotNull CurrentStaff actor, @NotNull @Valid StaffUpsertReq req) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.STAFF_CREATE);

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Resolve role and validate uniqueness
        RoleEntity roleEntity = roleHelperService.findActiveInScopeByIdOrThrow(actor, req.getRoleId());
        assertUniqueness(actor.getFacilityId(), req, null);

        // Create and persist staff entity
        StaffEntity staffEntity = buildAndSaveStaffEntity(actor, req, roleEntity);

        // Handle doctor entity if role is doctor
        if (roleEntity.getType().isDoctor()) {
            DoctorEntity doctorEntity = buildDoctorEntity(Long.parseLong(actor.getActorId()), staffEntity, req.getDoctorDetails());
            doctorRepo.save(doctorEntity);
        }

        // Create account setup tokens and send notifications
        initiateAccountSetupAndNotify(staffEntity);

        return staffDetailsHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
    }

    //#endregion


    //#region Public API - Update

    /**
     * Updates an existing staff member's information.
     * Staff can update their own information, or users with STAFF_EDIT permission can update others.
     *
     * @param actor The current user performing the action
     * @param req   Staff update request with modified information
     * @return Details of the updated staff member
     * @throws HttpException if update fails due to validation or database errors
     *                       Code Review: COMPLETED
     */
    @Transactional
    public StaffDetails updateStaff(@NotNull CurrentStaff actor, @NotNull @Valid StaffUpsertReq req) {
        // Check permissions if updating another staff member
        if (!actor.getId().equals(req.getStaffId())) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch existing staff and validate
        StaffEntity staffEntity = staffHelperService.findActiveByIdInScopeOrThrow(actor, req.getStaffId());
        RoleEntity roleEntity = roleHelperService.findInScopeByIdOrThrow(actor, staffEntity.getRoleId());

        // Validate uniqueness excluding current staff
        assertUniqueness(actor.getFacilityId(), req, req.getStaffId());

        // Clone for audit trail
        StaffEntity oldStaffEntity = staffEntity.clone();

        // Update staff entity
        applyStaffBasicInfo(staffEntity, req);
        if (req.getPassword() != null) {
            staffEntity.setPasswordHash(passwordService.encode(req.getPassword()));
        }
        staffEntity.setUpdatedBy(actor.getActorId());
        staffEntity = staffRepo.save(staffEntity);

        // Handle doctor entity if role is doctor
        DoctorEntity doctorEntity = null;
        DoctorEntity oldDoctorEntity = null;
        if (roleEntity.getType().isDoctor()) {
            doctorEntity = fetchDoctorEntityOrThrow(req.getStaffId(), roleEntity.getRoleId());
            oldDoctorEntity = doctorEntity.clone();
            updateDoctorEntity(doctorEntity, staffEntity, req.getDoctorDetails(), actor);
            doctorEntity = doctorRepo.save(doctorEntity);
        }

        // Audit changes
        auditHelperService.auditUpdates(staffEntity, oldStaffEntity, actor);
        if (oldDoctorEntity != null) {
            auditHelperService.auditUpdates(doctorEntity, oldDoctorEntity, actor);
        }

        return staffDetailsHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
    }

    /**
     * Updates doctor's profile with the provided information.
     * Staff can only update their own doctor profile or users with STAFF_EDIT permission can update others.
     *
     * @param actor   The current user performing the action
     * @param staffId The staff ID to update (null to update own profile)
     * @param req     Doctor profile update request
     * @return Updated doctor profile details
     * @throws HttpException if update fails
     *                       Code Review: COMPLETED
     */
    @Transactional
    public DoctorDetails updateDoctorProfile(
            @NotNull CurrentStaff actor,
            @NotNull Long staffId,
            @NotNull @Valid DoctorProfileUpdateReq req
    ) {
        // Check permissions if updating another staff member
        if (!actor.getId().equals(staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch and validate staff entity
        staffRepo.findByFacilityIdAndStaffId(actor.getFacilityId(), staffId).orElseThrow();
        DoctorEntity doctorEntity = doctorRepo.findById(staffId).orElseThrow();

        // Clone for audit
        DoctorEntity oldDoctorEntity = doctorEntity.clone();

        // Update doctor profile fields
        doctorEntity.setQualification(req.getQualification());
        doctorEntity.setSpeciality(req.getSpeciality());
        doctorEntity.setRegistrationNo(req.getRegistrationNo());
        doctorEntity.setCareerStartDate(req.getCareerStartDate());
        doctorEntity.setYearsOfExperience(req.getCareerStartDate() != null ? DateFns.years(req.getCareerStartDate()) : null);
        doctorEntity.setDoctorProfileCompleted(true);
        doctorEntity.setUpdatedBy(actor.getId());
        doctorEntity = doctorRepo.save(doctorEntity);

        // Audit changes
        auditHelperService.auditUpdates(doctorEntity, oldDoctorEntity, actor);

        return staffDetailsHelper.buildDoctorDetailsRawFromEntity(doctorEntity);
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Consolidated uniqueness validation for both create and update operations.
     *
     * @param excludeStaffId null for create, staffId for update (to exclude current record)
     */
    private void assertUniqueness(Long facilityId, StaffUpsertReq req, Long excludeStaffId) {
        boolean isUpdate = excludeStaffId != null;

        if (checkUsernameExists(facilityId, req.getUsername(), excludeStaffId, isUpdate)) {
            throw failUniqueness(isUpdate, MStaffMgmt.upsert_staff_username_conflict_details);
        }
        if (checkEmailExists(facilityId, req.getEmail(), excludeStaffId, isUpdate)) {
            throw failUniqueness(isUpdate, MStaffMgmt.upsert_staff_email_conflict_details);
        }
        if (req.getPhone() != null && checkPhoneExists(facilityId, req.getPhone(), excludeStaffId, isUpdate)) {
            throw failUniqueness(isUpdate, MStaffMgmt.upsert_staff_phone_conflict_details);
        }
    }

    private boolean checkUsernameExists(Long facilityId, String username, Long excludeStaffId, boolean isUpdate) {
        return isUpdate
                ? staffRepo.existsByFacilityIdAndUsernameIgnoreCaseAndStaffIdNot(facilityId, username, excludeStaffId)
                : staffRepo.existsByFacilityIdAndUsernameIgnoreCase(facilityId, username);
    }

    private boolean checkEmailExists(Long facilityId, String email, Long excludeStaffId, boolean isUpdate) {
        return isUpdate
                ? staffRepo.existsByFacilityIdAndEmailAndStaffIdNot(facilityId, email, excludeStaffId)
                : staffRepo.existsByFacilityIdAndEmail(facilityId, email);
    }

    private boolean checkPhoneExists(Long facilityId, String phone, Long excludeStaffId, boolean isUpdate) {
        return isUpdate
                ? staffRepo.existsByFacilityIdAndPhoneAndStaffIdNot(facilityId, phone, excludeStaffId)
                : staffRepo.existsByFacilityIdAndPhone(facilityId, phone);
    }

    private HttpException failUniqueness(boolean isUpdate, MStaffMgmt messageKey) {
        HttpError error = HttpError.conflict(ms.get(messageKey));
        return isUpdate ? failUpdateStaff(error) : failCreateStaff(error);
    }

    //#endregion


    //#region Entity Builders - Staff

    /**
     * Creates and persists a new staff entity from the request.
     */
    private StaffEntity buildAndSaveStaffEntity(CurrentStaff actor, StaffUpsertReq req, RoleEntity roleEntity) {
        StaffEntity staffEntity = new StaffEntity();

        // Set core identifiers
        staffEntity.setFacilityId(actor.getFacilityId());
        staffEntity.setBranchId(actor.getBranchId());
        // TODO: Branch id assignment should be handled once branch feature is confirmed
        staffEntity.setRoleId(roleEntity.getRoleId());
        staffEntity.setIsActive(true);

        // Set basic information
        applyStaffBasicInfo(staffEntity, req);

        // Set password if provided
        if (req.getPassword() != null) {
            staffEntity.setPasswordHash(passwordService.encode(req.getPassword()));
        }

        // Set audit fields
        staffEntity.setCreatedBy(actor.getId());
        staffEntity.setUpdatedBy(actor.getActorId());

        return staffRepo.save(staffEntity);
    }

    /**
     * Applies basic staff information fields from the request.
     */
    private void applyStaffBasicInfo(StaffEntity staffEntity, StaffUpsertReq req) {
        staffEntity.setFirstName(req.getFirstName());
        staffEntity.setLastName(req.getLastName());
        staffEntity.setUsername(req.getUsername());
        staffEntity.setEmail(req.getEmail());
        staffEntity.setPhone(req.getPhone());
        staffEntity.setGender(req.getGender());
        staffEntity.setShowProfilePicture(req.getShowProfilePicture());
    }

    //#endregion


    //#region Entity Builders - Doctor

    /**
     * Creates a new doctor entity linked to the staff member.
     */
    private DoctorEntity buildDoctorEntity(Long actorId, StaffEntity staffEntity,
                                           StaffUpsertReq.DoctorDetails doctorDetails) {
        DoctorEntity doctorEntity = new DoctorEntity();

        doctorEntity.setStaffId(staffEntity.getStaffId());
        doctorEntity.setCreatedBy(actorId);
        doctorEntity.setUpdatedBy(actorId);

        // Set doctor-specific fields if provided
        applyDoctorDetails(doctorEntity, staffEntity, doctorDetails);

        return doctorEntity;
    }

    /**
     * Fetches doctor entity or throws DataIntegrityException if not found.
     */
    private DoctorEntity fetchDoctorEntityOrThrow(Long staffId, Long roleId) {
        return doctorRepo.findById(staffId).orElseThrow(() ->
                new DataIntegrityException("Doctor entity not found for staffId: " + staffId + " with doctor role id: " + roleId));
    }

    /**
     * Updates doctor entity with request data.
     */
    private void updateDoctorEntity(DoctorEntity doctorEntity, StaffEntity staffEntity,
                                    StaffUpsertReq.DoctorDetails doctorDetails, CurrentStaff actor) {
        doctorEntity.setUpdatedBy(actor.getId());
        applyDoctorDetails(doctorEntity, staffEntity, doctorDetails);
        updateDoctorProfileCompletionStatus(doctorEntity);
    }

    /**
     * Applies doctor details from the request to the entity.
     * Shared between create and update operations.
     */
    private void applyDoctorDetails(DoctorEntity doctorEntity, StaffEntity staffEntity,
                                    StaffUpsertReq.DoctorDetails doctorDetails) {
        if (doctorDetails == null) {
            return;
        }

        if (StringUtils.isBlank(staffEntity.getSalutation())) {
            staffEntity.setSalutation("Dr.");
        }
        doctorEntity.setSpeciality(doctorDetails.getSpeciality());
        doctorEntity.setQualification(doctorDetails.getQualification());
        doctorEntity.setRegistrationNo(doctorDetails.getRegistrationNo());
        doctorEntity.setCareerStartDate(doctorDetails.getCareerStartDate());
        doctorEntity.setYearsOfExperience(doctorDetails.getCareerStartDate() != null
                ? DateFns.years(doctorDetails.getCareerStartDate())
                : null);
    }

    /**
     * Updates doctor profile completion status based on current values.
     */
    private void updateDoctorProfileCompletionStatus(DoctorEntity doctorEntity) {
        boolean professionalDetailsCompleted = accountSetupHelper.computeDoctorProfileSetupStatusBasedOnValues(doctorEntity);
        if (professionalDetailsCompleted && !Boolean.TRUE.equals(doctorEntity.getDoctorProfileCompleted())) {
            doctorEntity.setDoctorProfileCompleted(true);
            doctorEntity.setDoctorProfileSetupSkippedAt(null);
        }
    }

    //#endregion


    //#region Notification Helpers

    /**
     * Creates account setup tokens and schedules notifications after transaction commit.
     */
    private void initiateAccountSetupAndNotify(StaffEntity staffEntity) {
        // Create initial login token
        int tokenExpiryMinutes = idaConfigHelper.getInitAccountSetupTokenExpiryMinutes(staffEntity.getFacilityId());
        UserTokenEntity userToken = userTokenService.createToken(
                UserType.STAFF,
                staffEntity.getFacilityId(),
                staffEntity.getStaffId(), null,
                tokenExpiryMinutes, false
        );
        AccountCreatedStaffDto accountCreatedStaffDto = new AccountCreatedStaffDto();
        accountCreatedStaffDto.setBase(notificationDtoHelper.buildBaseDto(staffEntity.getFacilityId()));
        accountCreatedStaffDto.setStaffFullName(appStrFormatter.fullName(staffEntity.getFirstName(), staffEntity.getLastName(), staffEntity.getSalutation()));
        accountCreatedStaffDto.setLoginLink(appLinkService.getTokenLoginUrl(staffEntity.getFacilityId(), userToken.getToken()));

        // Send notification after transaction commits successfully
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                NotificationRecipient notificationRecipient = new NotificationRecipient();
                notificationRecipient.setEmail(staffEntity.getEmail());
                notificationRecipient.setPhoneNumber(staffEntity.getPhone());
                notificationRecipient.setWhatsappNumber(staffEntity.getPhone());
                notificationSender.sendNotificationAsync(
                        NotificationUseCases.ACCOUNT_CREATED_STAFF,
                        notificationRecipient,
                        accountCreatedStaffDto
                );
            }
        });
    }
    //#endregion


    //#region Error Helpers

    /**
     * Helper method to wrap HttpError into an HttpException with create staff title.
     */
    private HttpException failCreateStaff(HttpError error) {
        return HttpException.fromError(ms.get(MStaffMgmt.create_staff_failed_title), error);
    }

    /**
     * Helper method to wrap HttpError into an HttpException with update staff title.
     */
    private HttpException failUpdateStaff(HttpError error) {
        return HttpException.fromError(ms.get(MStaffMgmt.update_staff_failed_title), error);
    }

    //#endregion
}