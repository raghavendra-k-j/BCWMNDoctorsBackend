package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientSignUpResponse;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordEntity;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordHelper;
import sentia.aryamba.clinic_mgmt.modules.userpassword.UserPasswordRepo;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenEntity;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenNotificationService;
import sentia.aryamba.clinic_mgmt.modules.usertoken.UserTokenService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Handles Patient Create, Update and Deactivate operations.
 * All are written in a single service for simplicity, can be split later if needed.
 */
@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class PatientUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final PatientHelperService patientHelperService;
    private final PatientDetailHelper patientDetailHelper;
    private final PatientRepo patientRepo;
    private final UserPasswordHelper userPasswordHelper;
    private final UserPasswordRepo userPasswordRepo;
    private final UserTokenService userTokenService;
    private final UserTokenNotificationService userTokenNotificationService;
    private final IDAConfigHelper idaConfigHelper;
    private final BranchRepo branchRepo;
    private final NotificationMessageHandler notificationMessageHandler;


    //#region Upsert Patient
    @SneakyThrows
    @Transactional
    public PatientDetails upsertPatient(CurrentActor actor, @Valid PatientUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        PatientUpsertContext ctx = new PatientUpsertContext();
        if(actor != null)
        ctx.setActor(actor);
        ctx.setUpdate(req.getPatientId() != null);

       /* // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_CREATE);
        }*/

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            PatientEntity existingPatient = patientHelperService.findActiveByIdInScopeOrThrow(actor, req.getPatientId());
            ctx.setExistingPatient(existingPatient);
        }

        // Do Update
        ResEither<HttpError, PatientEntity> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }


        // Build and Return patient Detail
        PatientEntity savedEntity = upsertEither.getValue();

        // Create and save onboarding token within the same transaction (only for new patients)
        if (!ctx.isUpdate()) {
            // Create Token for Account Setup
            UserPasswordEntity userPasswordEntity = userPasswordHelper.createToken(UserType.PATIENT, savedEntity.getFacilityId(), null, savedEntity.getPatientId());
            userPasswordRepo.save(userPasswordEntity);

            // Create initial login token
            int expiryMinutes = idaConfigHelper.getInitAccountSetupTokenExpiryMinutes(savedEntity.getFacilityId());
            UserTokenEntity userToken = userTokenService.createToken(UserType.PATIENT, savedEntity.getFacilityId(), null, savedEntity.getPatientId(), expiryMinutes, false);

            // Send notification after transaction commits successfully
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    userTokenNotificationService.sendToPatient(savedEntity.getPatientId(), userToken);
                }
            });
        }

        return patientDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    /**
     * Handles Patient Sign Up - creates patient and returns account setup token.
     * This is a wrapper around upsertPatient that also returns the token.
     */
    @SneakyThrows
    @Transactional
    public PatientSignUpResponse patientSignUp(CurrentActor actor, @Valid PatientUpsertReq req) {
        // 1. Create patient using existing logic
        PatientDetails patientDetails = upsertPatient(actor, req);

        // 2. Fetch the created token for this patient
        Optional<UserTokenEntity> tokenOpt = userTokenService.findActiveTokenForPatient(
            patientDetails.getPatientId());

        // 3. Build and return response
        PatientSignUpResponse response = new PatientSignUpResponse();
        response.setPatientDetails(patientDetails);
        response.setToken(tokenOpt.map(UserTokenEntity::getToken).orElse(null));
        return response;
    }

    @Transactional
    private ResEither<HttpError, PatientEntity> doUpdatePatient(CurrentActor actor, PatientUpsertReq req, PatientUpsertContext ctx) {
//        BranchEntity branchEntity  = null;
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Patient Entity
        PatientEntity oldPatientEntity = ctx.isUpdate() ? ctx.getExistingPatient().clone() : null;

        /*if(actor != null)
         branchEntity = branchRepo.findFirstByFacilityId(actor.getFacilityId());
*/

//       26Nov2025 Arpitha
        if (!ctx.isUpdate()) {
            String patientId = generateNewPatientId(req.getBranchId(), req.getFacilityId());
            req.setPatientId(patientId);
        }

        PatientEntity patientEntity = buildPatientEntity(req, ctx,req.getBranchId());

        if(!ctx.isUpdate()){
            /// Todo When its only Registration of the Patient - Send Whatsapp Notification
            String patientPhoneNumber = patientEntity.getPhone();
            if(patientPhoneNumber == null || patientPhoneNumber.isEmpty()){
                patientPhoneNumber = patientEntity.getPhoneSecondary();
            }
            if(patientPhoneNumber == null || patientPhoneNumber.isEmpty()){
                log.error("Phone Number Not found for Patient {} So, Unable to Send Notification", patientEntity.getPatientId());
            }
            notificationMessageHandler.triggerNotification(patientEntity, NotificationUseCase.PatientRegistration, patientPhoneNumber);
        }
        // Persist Patient Entity
        patientEntity = patientRepo.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }


    private HttpError performUniquenessValidation(PatientUpsertReq req, PatientUpsertContext ctx) {
        // Check Hospital No Uniqueness
        boolean existsByHospitalNo = true;
        Long facilityId;
        if (ctx.isUpdate()) {
            facilityId = ctx.getExistingPatient().getFacilityId();
            existsByHospitalNo = patientRepo.existsByFacilityIdAndHospitalNoAndPatientIdNot(
                    facilityId,
                    req.getHospitalNo(),
                    ctx.getExistingPatient().getPatientId()
            );
        } else {
//            facilityId = ctx.getActor().getFacilityId();
            facilityId = req.getFacilityId();
            existsByHospitalNo = patientRepo.existsByFacilityIdAndHospitalNo(facilityId, req.getHospitalNo());
        }
        if (existsByHospitalNo && req.getHospitalNo() != null && !req.getHospitalNo().trim().isEmpty()) {
            return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_hospital_no_conflict_details));
        }

        // Check Email Uniqueness
        if (StringUtils.isNotBlank(req.getEmail())) {
            boolean existsByEmail;
            if (ctx.isUpdate()) {
                existsByEmail = patientRepo.existsByFacilityIdAndEmailAndPatientIdNot(
                        facilityId,
                        req.getEmail(),
                        ctx.getExistingPatient().getPatientId()
                );
            } else {
                existsByEmail = patientRepo.existsByFacilityIdAndEmail(facilityId, req.getEmail());
            }
            if (existsByEmail) {
                return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_email_conflict_details));
            }
        }

        // Check Phone Uniqueness
        if (StringUtils.isNotBlank(req.getPhone())) {
            boolean existsByPhone;
            if (ctx.isUpdate()) {
                existsByPhone = patientRepo.existsByFacilityIdAndPhoneAndPatientIdNot(
                        facilityId,
                        req.getPhone(),
                        ctx.getExistingPatient().getPatientId()
                );
            } else {
                existsByPhone = patientRepo.existsByFacilityIdAndPhone(facilityId, req.getPhone());
            }
            if (existsByPhone) {
                return HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_phone_conflict_details));
            }
        }

        return null;
    }


    // Build Patient Entity from Request and Context
    private PatientEntity buildPatientEntity(PatientUpsertReq req, PatientUpsertContext ctx, Long branchId) {
        PatientEntity entity = ctx.isUpdate() ? ctx.getExistingPatient() : new PatientEntity();

        CurrentActor actor = ctx.getActor();
        if (!ctx.isUpdate()) {
            entity.setPatientId(req.getPatientId());
            entity.setFacilityId(req.getFacilityId());
            // TODO: Branch Id logic is not clear, so not setting it now

            if(actor !=null )
            entity.setCreatedBy(actor.getId().toString());
            else
                entity.setCreatedBy(req.getPatientId());
        }
        if(actor !=null )
        entity.setUpdatedBy(actor.getId());;

        // Basic Fields
        entity.setBranchId(branchId); // TODO: Remove it once branch logic is clear
        entity.setHospitalNo(req.getHospitalNo());
        entity.setRegMode(req.getRegMode());
        entity.setName(req.getName());
        entity.setDob(req.getDob());
        entity.setAge(DateFns.years(req.getDob()));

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

        entity.setSalutation(req.getSalutation());
        entity.setMarriageStatus(req.getMaritalStatus());
        entity.setAuthorize(req.getAuthorize());
        entity.setAgree(req.getAgree());
        entity.setAccountCreatedBy(req.getAccountCreatedBy());
        entity.setRegDate(req.getRegDate());
        entity.setRegTime(req.getRegTime());

        return entity;
    }
    //#endregion


    //#region Deactivate Patient

    /**
     * Deactivate the patient by patient ID.
     */
    @Transactional
    public PatientDetails deactivatePatient(@NotNull CurrentActor actor, @NotNull String patientId, @NotBlank String reason) {
        // Permission Check
//        staffAccessService.checkPermission(actor, Permissions.PATIENT_DEACTIVATE);

        // Sanitize reason
        reason = StringUtils.trimToNull(reason);

        // Fetch Patient
        var patientEntity = patientHelperService.findByIdInScopeOrThrow(actor, patientId);

        // If already inactive, silently return patient details
        if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
            return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
        }

        // Clone old entity for audit
        PatientEntity oldEntity = patientEntity.clone();

        // Deactivate
        LocalDateTime now = LocalDateTime.now();
        patientEntity.setIsActive(false);
        patientEntity.setInactivatedAt(now);
        patientEntity.setInactivatedReason(reason);
        patientEntity.setUpdatedBy(actor.getId());;

        // Persist Patient
        patientEntity = patientRepo.save(patientEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit Changes
        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

        // Build and Return Patient Details
        return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
    }
    //#endregion

//    @Transactional
//    private synchronized  Long generateNewPatientId(Long branchId,Long facilityId) {
//
//        Long newPatientId ;
//        Long maxPregNo = patientRepo.findMaxPatientId(branchId);
//
//        String strMaxPregNo = maxPregNo.toString();
//        int sequence = Integer.parseInt(strMaxPregNo.substring(12));
//        sequence++;
//
//
//

    /// /        maxPregNo = sequence +1;
    /// /        String strMaxNo = ""+maxPregNo;
//
//        String strNewPatientId = ""+facilityId + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)+sequence;
//
//        newPatientId = Long.parseLong(strNewPatientId);
//
//        return newPatientId;
//    }
//    @Transactional
//    private synchronized Long generateNewPatientId(Long branchId, Long facilityId) {
//        Long maxPatientId = patientRepo.findMaxPatientId(branchId);
//
//        int nextSequence = 1;
//        if (maxPatientId != null) {
//            String strMax = maxPatientId.toString();
//            String datePrefix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
//            String prefix = facilityId + datePrefix;
//
//            if (strMax.startsWith(prefix) && strMax.length() > prefix.length()) {
//                String seqPart = strMax.substring(prefix.length());
//                nextSequence = Integer.parseInt(seqPart) + 1;
//            }
//        }
//
//        String newIdStr = facilityId + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + nextSequence;
//        return Long.parseLong(newIdStr);
//    }
    @Transactional
    private synchronized String generateNewPatientId(Long branchId, Long facilityId) {

//        String datePrefix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = "WMN" + year;

        String maxPatientId = patientRepo.findLatestPatientId(facilityId,prefix);

        int nextSequence = 1;

        if (maxPatientId != null) {
            String strMax = maxPatientId.toString();

            if (strMax.startsWith(prefix)) {
                String seqPart = strMax.substring(prefix.length());
                nextSequence = Integer.parseInt(seqPart) + 1;
            }
        }

        // FIX: zero-pad sequence (4 digits)
        String newIdStr = prefix +  nextSequence;
        return newIdStr;
    }


}
