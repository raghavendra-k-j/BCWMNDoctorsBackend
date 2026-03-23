package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedPatientDto;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientSignUpResponse;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.repo.PatientStatusRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordEntity;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordHelper;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordRepo;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Handles Patient Create, Update and Deactivate operations.
 */
@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class PatientUpsertService {


    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final AppLinkService appLinkService;
    private final PatientHelperService patientHelperService;
    private final PatientDetailHelper patientDetailHelper;
    private final PatientRepo patientRepo;
    private final UserPasswordHelper userPasswordHelper;
    private final UserPasswordRepo userPasswordRepo;
    private final UserTokenService userTokenService;
    private final IDAConfigHelper idaConfigHelper;
    private final NotificationMessageHandler notificationMessageHandler;
    private final NotificationDtoHelper notificationDtoHelper;
    private final NotificationSender notificationSender;
    private final PatientStatusRepo patientStatusRepo;

    //#region Error Handlers
    private HttpException failCreatePatient(HttpError error) {
        return HttpException.fromError(ms.get(MPatientMgmt.create_patient_failed_title), error);
    }

    private HttpException failUpdatePatient(HttpError error) {
        return HttpException.fromError(ms.get(MPatientMgmt.update_patient_failed_title), error);
    }
    //#endregion

    //#region Upsert Patient Operations

    /**
     * Creates or updates a patient record.
     * For new patients, also creates and sends user token for account setup.
     */
    @Transactional
    public PatientDetails upsertPatient(CurrentActor actor, @Valid PatientUpsertReq req) {
        // Trim input
        StringTrimmer.trimAllStringsToNull(req);

        // Determine if this is an update operation
        boolean isUpdate = req.getPatientId() != null;

        // For updates, fetch existing patient
        PatientEntity existingPatient = null;
        PatientEntity oldPatientEntity = null;
        if (isUpdate) {
            existingPatient = patientHelperService.findActiveByIdInScopeOrThrow(actor, req.getPatientId());
            oldPatientEntity = existingPatient.clone();
        }

        // Validate uniqueness
        validatePatientUniqueness(req, isUpdate, existingPatient);

        // Build entity
        PatientEntity patientEntity = buildPatientEntity(req, isUpdate, existingPatient, actor);

        // Persist to database
        patientEntity = persistPatient(patientEntity, isUpdate, oldPatientEntity, actor);

        // Create and send user token (new patients only)
        if (!isUpdate) {
            createUserTokenAndSendNotification(patientEntity);
        }

        // Build and return response
        return patientDetailHelper.buildPatientDetailsFromEntity(patientEntity);
    }

    private void validatePatientUniqueness(PatientUpsertReq req, boolean isUpdate, PatientEntity existingPatient) {
        Long facilityId = isUpdate ? existingPatient.getFacilityId() : req.getFacilityId();
        String excludePatientId = isUpdate ? existingPatient.getPatientId() : null;

        // Check Hospital No
        if (req.getHospitalNo() != null && !req.getHospitalNo().trim().isEmpty()) {
            boolean exists = isUpdate
                    ? patientRepo.existsByFacilityIdAndHospitalNoAndPatientIdNot(facilityId, req.getHospitalNo(), excludePatientId)
                    : patientRepo.existsByFacilityIdAndHospitalNo(facilityId, req.getHospitalNo());

            if (exists) {
                throw isUpdate
                        ? failUpdatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_hospital_no_conflict_details)))
                        : failCreatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_hospital_no_conflict_details)));
            }
        }

        // Check Email
        if (StringUtils.isNotBlank(req.getEmail())) {
            boolean exists = isUpdate
                    ? patientRepo.existsByFacilityIdAndEmailAndPatientIdNot(facilityId, req.getEmail(), excludePatientId)
                    : patientRepo.existsByFacilityIdAndEmail(facilityId, req.getEmail());

            if (exists) {
                throw isUpdate
                        ? failUpdatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_email_conflict_details)))
                        : failCreatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_email_conflict_details)));
            }
        }

        // Check Phone
        if (StringUtils.isNotBlank(req.getPhone())) {
            boolean exists = isUpdate
                    ? patientRepo.existsByFacilityIdAndPhoneAndPatientIdNot(facilityId, req.getPhone(), excludePatientId)
                    : patientRepo.existsByFacilityIdAndPhone(facilityId, req.getPhone());

            if (exists) {
                throw isUpdate
                        ? failUpdatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_phone_conflict_details)))
                        : failCreatePatient(HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_phone_conflict_details)));
            }
        }
    }

    private PatientEntity buildPatientEntity(PatientUpsertReq req, boolean isUpdate, PatientEntity existingPatient, CurrentActor actor) {
        PatientEntity entity = isUpdate ? existingPatient : new PatientEntity();

        // Set IDs for new patient
        if (!isUpdate) {
            String patientId = generateNewPatientId(req.getBranchId(), req.getFacilityId());
            entity.setPatientId(patientId);
            entity.setFacilityId(req.getFacilityId());
            entity.setCreatedBy(actor != null ? actor.getActorId() : patientId);
        }

        // Set updater
        if (actor != null) {
            entity.setUpdatedBy(actor.getActorId());
        }

        // Basic Fields
        entity.setBranchId(req.getBranchId());
        entity.setHospitalNo(req.getHospitalNo());
        entity.setRegMode(req.getRegMode());
        entity.setName(req.getName());
        entity.setDob(req.getDob());
//        entity.setAgeInYears(DateFns.years(req.getDob()));
        entity.setAgeInYears(req.getAgeInYears());
        entity.setAgeInMonths(req.getAgeInMonths());


        // Contact Details
        entity.setPhone(req.getPhone());
        entity.setWhatsappNo(req.getWhatsappNo());
        entity.setPhoneSecondary(req.getPhoneSecondary());
        entity.setEmail(req.getEmail());
        entity.setOccupation(req.getOccupation());

        // Address Details
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLine2(req.getAddressLine2());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setCountry(req.getCountry());
        entity.setPincode(req.getPincode());

        // Husband Details
        entity.setHusbandName(req.getHusbandName());
        entity.setHusbandOccupation(req.getHusbandOccupation());
        entity.setHusbandBloodGroup(req.getHusbandBloodGroup());
        entity.setHusbandBloodRhFactor(req.getHusbandBloodRhFactor());

        // Medical Details
        entity.setBloodGroup(req.getBloodGroup());
        entity.setBloodRhFactor(req.getBloodRhFactor());
        entity.setMenstrualCycle(req.getMenstrualCycle());
        entity.setRiskFactors(req.getRiskFactors());
        entity.setPlanOfManagement(req.getPlanOfManagement());
        entity.setBasicComments(req.getBasicComments());
        entity.setConsultantIncharge(req.getConsultantIncharge());

        // Emergency Contact
        entity.setEmergencyContactName(req.getEmergencyContactName());
        entity.setEmergencyContactRelationship(req.getEmergencyContactRelationship());
        entity.setEmergencyContactPhone(req.getEmergencyContactPhone());

        // Other Fields
        entity.setSalutation(req.getSalutation());
        entity.setMarriageStatus(req.getMaritalStatus());
        entity.setAuthorize(req.getAuthorize());
        entity.setAgree(req.getAgree());
        entity.setAccountCreatedBy(req.getAccountCreatedBy());
        entity.setRegDate(req.getRegDate());
        entity.setRegTime(req.getRegTime());

        entity.setUpdatedAt(LocalDateTime.now());

        return entity;
    }

    private PatientEntity persistPatient(PatientEntity patientEntity, boolean isUpdate, PatientEntity oldPatientEntity, CurrentActor actor) {
        // Clone for audit (update only)
//        PatientEntity oldPatientEntity = null;
       /* if (isUpdate && existingPatient != null) {
            oldPatientEntity = existingPatient.clone();
        }*/

        // Save to database
        PatientEntity savedEntity = patientRepo.save(patientEntity);

        // Perform audit for updates
        if (isUpdate && actor != null) {
            auditHelperService.auditUpdates(savedEntity, oldPatientEntity, actor);
        }

//        insert to patient status tabel if patient has risk
//        persistPatientStatus(patientEntity.getPatientId(),patientEntity.getAge(), patientEntity.getBloodRhFactor());

        return savedEntity;
    }


    @Transactional
    private synchronized String generateNewPatientId(Long branchId, Long facilityId) {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = "WMN" + year;

        String maxPatientId = patientRepo.findLatestPatientId(facilityId, prefix);

        int nextSequence = 1;

        if (maxPatientId != null) {

            if (maxPatientId.startsWith(prefix)) {
                String seqPart = maxPatientId.substring(prefix.length());
                nextSequence = Integer.parseInt(seqPart) + 1;
            }
        }

        return prefix + nextSequence;
    }

    private void createUserTokenAndSendNotification(PatientEntity patientEntity) {
        // Create password token for account setup
        UserPasswordEntity userPasswordEntity = userPasswordHelper.createToken(
                UserType.PATIENT,
                patientEntity.getFacilityId(),
                null,
                patientEntity.getPatientId()
        );
        userPasswordRepo.save(userPasswordEntity);

        // Create initial login token
        int expiryMinutes = idaConfigHelper.getInitAccountSetupTokenExpiryMinutes(patientEntity.getFacilityId());
        UserTokenEntity userToken = userTokenService.createToken(
                UserType.PATIENT,
                patientEntity.getFacilityId(),
                null,
                patientEntity.getPatientId(),
                expiryMinutes,
                false
        );

        // Build notification DTO
        AccountCreatedPatientDto accountCreatedPatientDto = new AccountCreatedPatientDto();
        accountCreatedPatientDto.setBase(notificationDtoHelper.buildBaseDto(patientEntity.getFacilityId()));
        accountCreatedPatientDto.setPatientId(patientEntity.getPatientId());
        accountCreatedPatientDto.setPatientFullName(patientEntity.getFullName());
        accountCreatedPatientDto.setLoginLink(appLinkService.getTokenLoginUrl(patientEntity.getFacilityId(), userToken.getToken()));

        // Send notification after transaction commits
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // Send email notification via NotificationSender
                try {
                    NotificationRecipient recipient = new NotificationRecipient();
                    recipient.setEmail(patientEntity.getEmail());
                    notificationSender.sendNotificationAsync(
                            MessageTemplateKeys.ACCOUNT_CREATED_PATIENT,
                            recipient,
                            accountCreatedPatientDto
                    );
                    log.info("Account setup email sent to patient after commit: {}", patientEntity.getPatientId());
                } catch (Exception e) {
                    log.error("Failed to send account setup email to patient {}: {}", patientEntity.getPatientId(), e.getMessage(), e);
                }

                // Trigger SMS/WhatsApp notification for registration success
                String patientPhoneNumber = patientEntity.getPhone();
                String whatsAppPhoneNumber = patientEntity.getWhatsappNo();

                if (patientPhoneNumber == null || patientPhoneNumber.isEmpty()) {
                    patientPhoneNumber = patientEntity.getPhoneSecondary();
                }

                if (patientPhoneNumber == null || patientPhoneNumber.isEmpty()) {
                    log.error("Phone Number Not found for Patient {} So, Unable to Send SMS Notification", patientEntity.getPatientId());
                }

                if (whatsAppPhoneNumber == null || whatsAppPhoneNumber.isEmpty()) {
                    log.error("WhatsApp Number Not found for Patient {} So, Unable to Send WhatsApp Notification", patientEntity.getPatientId());
                }

                notificationMessageHandler.triggerNotification(patientEntity, NotificationUseCase.PatientRegistrationSuccess, patientPhoneNumber, whatsAppPhoneNumber);
            }
        });
    }

    /**
     * Creates a new patient via self-registration/signup.
     * Returns patient details along with the account setup URL.
     * Also sends email notification with login token.
     */
    @Transactional
    public PatientSignUpResponse signUpPatient(CurrentActor actor, @Valid PatientUpsertReq req) {
        // Trim input
        StringTrimmer.trimAllStringsToNull(req);

        // Ensure this is a create operation (no patientId)
        if (req.getPatientId() != null) {
            throw failCreatePatient(HttpError.badRequest("Patient ID should not be provided for signup"));
        }

        // Validate uniqueness
        validatePatientUniqueness(req, false, null);

        // Build entity
        PatientEntity patientEntity = buildPatientEntity(req, false, null, actor);

        // Persist to database
        patientEntity = persistPatient(patientEntity, false, null, actor);

        // Create user token
        UserTokenEntity userToken = createUserToken(patientEntity);

        // Get full account setup URL from AppLinkService
        String accountSetupUrl = appLinkService.getTokenLoginUrl(patientEntity.getFacilityId(), userToken.getToken());

        // Build notification DTO
        AccountCreatedPatientDto accountCreatedPatientDto = new AccountCreatedPatientDto();
        accountCreatedPatientDto.setBase(notificationDtoHelper.buildBaseDto(patientEntity.getFacilityId()));
        accountCreatedPatientDto.setPatientId(patientEntity.getPatientId());
        accountCreatedPatientDto.setPatientFullName(patientEntity.getFullName());
        accountCreatedPatientDto.setLoginLink(accountSetupUrl);

        // Send email notification with login token after transaction commits
        final String patientId = patientEntity.getPatientId();
        final PatientEntity patientEntityForNotification = patientEntity;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    NotificationRecipient recipient = new NotificationRecipient();
                    recipient.setEmail(patientEntityForNotification.getEmail());
                    notificationSender.sendNotificationAsync(
                            MessageTemplateKeys.ACCOUNT_CREATED_PATIENT,
                            recipient,
                            accountCreatedPatientDto
                    );
                    log.info("Account setup email sent to patient: {}", patientId);
                } catch (Exception e) {
                    log.error("Failed to send account setup email to patient {}: {}", patientId, e.getMessage(), e);
                }
                try {
                    notificationMessageHandler.triggerNotification(patientEntityForNotification, NotificationUseCase.PatientRegistrationSuccess, patientEntityForNotification.getPhone(), patientEntityForNotification.getWhatsappNo());
                    log.info("Registration notification sent to patient: {}", patientId);
                } catch (Exception e) {
                    log.error("Failed to send registration notification to patient {}: {}", patientId, e.getMessage(), e);
                }
            }
        });

        // Build and return response with URL
        PatientDetails patientDetails = patientDetailHelper.buildPatientDetailsFromEntity(patientEntity);
        return new PatientSignUpResponse(patientDetails, accountSetupUrl);
    }

    @Transactional
    private UserTokenEntity createUserToken(PatientEntity patientEntity) {
        // Create password token for account setup
        UserPasswordEntity userPasswordEntity = userPasswordHelper.createToken(
                UserType.PATIENT,
                patientEntity.getFacilityId(),
                null,
                patientEntity.getPatientId()
        );
        userPasswordRepo.save(userPasswordEntity);

        // Create initial login token
        int expiryMinutes = idaConfigHelper.getInitAccountSetupTokenExpiryMinutes(patientEntity.getFacilityId());
        return userTokenService.createToken(
                UserType.PATIENT,
                patientEntity.getFacilityId(),
                null,
                patientEntity.getPatientId(),
                expiryMinutes,
                false
        );
    }
    //#endregion


    //#region Deactivate Patient Operations

    /**
     * Deactivates a patient record.
     */
    @Transactional
    public PatientDetails deactivatePatient(@NotNull CurrentActor actor, @NotNull String patientId, @NotBlank String reason) {
        // Sanitize reason
        reason = StringUtils.trimToNull(reason);

        // Fetch Patient
        PatientEntity patientEntity = patientHelperService.findByIdInScopeOrThrow(actor, patientId);

        // If already inactive, silently return patient details
        if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
            return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
        }

        // Clone old entity for audit
        PatientEntity oldEntity = patientEntity.clone();

        // Deactivate
        patientEntity.setIsActive(false);
        patientEntity.setInactivatedAt(java.time.LocalDateTime.now());
        patientEntity.setInactivatedReason(reason);
        patientEntity.setUpdatedBy(actor.getActorId());

        // Persist Patient
        patientEntity = patientRepo.save(patientEntity);

        // Audit Changes
        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

        // Build and Return Patient Details
        return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
    }

    //#endregion

    private void persistPatientStatus(String patientId, Integer age, RhFactor rhFactor) {

        PatientStatusEntity entity = new PatientStatusEntity();
        entity.setPatientId(patientId);
        entity.setStatus("Reg");
        if(age > 65 || (rhFactor != null && rhFactor.equals("RH-")))
            entity.setHasRiks(true);
        else
            entity.setHasRiks(false);
        entity.setPregnancyNumber(0);


        // 4. Save
        PatientStatusEntity saved = patientStatusRepo.save(entity);

    }


}
