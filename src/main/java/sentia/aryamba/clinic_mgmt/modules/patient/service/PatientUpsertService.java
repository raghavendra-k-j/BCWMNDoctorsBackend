package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patient.models.UpsertPatientRegReq;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PatientUpsertService {

    private final PatientRepository patientRepository;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final PatientHelperService patientHelperService;

    public PatientDetails updatePatient(CurrentStaff actor, UpsertPatientRegReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, PatientEntity> updateEither = doUpdatePatient(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MPatientMgmt.update_patient_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        PatientEntity updatedPatient = updateEither.getValue();
        return patientHelperService.buildPateientDetail(updatedPatient);
    }

    private ResEither<HttpError, PatientEntity> doUpdatePatient(CurrentStaff actor, UpsertPatientRegReq req) {
        // Fetch Existing patient
        PatientEntity entity = patientRepository
                .findByFacilityIdAndBranchIdAndPatientId(actor.getFacilityId(), actor.getBranchId(), req.getPatientId())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, MPatientMgmt.patient_not_found_details)));
        }

        // Clone for Audit
        PatientEntity oldEntity = entity.clone();

       /* // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }

        // Validate Description
        String descriptionError = normalizeAndValidateDescription(req, req.getDescription());
        if (descriptionError != null) {
            return ResEither.error(HttpError.badRequest(descriptionError));
        }

        // Uniqueness Check excluding current id
        boolean nameExists = roleRepo.existsByFacilityIdAndBranchIdAndNameAndIdNot(
                actor.getFacilityId(), actor.getBranchId(), req.getName(), req.getId()
        );
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }
*/

        // Update patient Entity

//        role.setFacilityId(req.getFacility_id());
//        role.setBranchId(req.getBranch_id());
//        role.setHospitalNo(req.getHospital_no());
        entity.setName(req.getName());
        entity.setDob(req.getDob());
        entity.setAge(req.getAge());
        entity.setProfilePictureUrl(req.getProfilePictureUrl());
        entity.setOccupation(req.getOccupation());
        entity.setPhone(req.getPhonePrimary());
        entity.setPhoneSecondary(req.getPhoneSecondary());
        entity.setWhatsappNumber(req.getWhatsappNumber());
        entity.setEmail(req.getEmail());
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLine2(req.getAddressLine2());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setCountry(req.getCountry());
        entity.setPincode(req.getPincode());
        entity.setBloodGroup(req.getBloodGroup());
        entity.setBloodRhFactor(req.getBloodRhFactor());
        entity.setHeight(req.getHeight());
        entity.setWeight(req.getWeight());
        entity.setHusbandName(req.getHusbandName());
        entity.setHusbandOccupation(req.getHusbandOccupation());
        entity.setHusbandBloodGroup(req.getHusbandBloodGroup());
        entity.setHusbandBloodRhFactor(req.getHusbandBloodRhFactor());
        entity.setEmergencyContactName(req.getEmergencyContactName());
        entity.setEmergencyContactRelationship(req.getEmergencyContactRelationship());
        entity.setEmergencyContactPhone(req.getEmergencyContactPhone());
        entity.setAllergies(req.getAllergies());
        entity.setRiskFactors(req.getRiskFactors());
        entity.setPlanOfManagement(req.getPlanOfManagement());
        entity.setPregnancyStatus(req.getPregnancyStatus());
        entity.setMensturalCycle(req.getMensturalCycle());
        entity.setConsultantIncharge(req.getConsultantIncharge());
        entity.setComments(req.getComments());
        entity.setPasswordHash(req.getPasswordHash());
        entity.setIsInitPasswordChanged(req.getIsInitPasswordChanged());
        entity.setTacAccepted(req.getTacAccept());
        entity.setTacAcceptedAt(req.getTacAcceptedAt());
       /* role.setIsActive(req.getIs_active());
        role.setInactivatedAt(req.getInactivated_at());
        role.setInactivatedReason(req.getInactivated_reason());
        role.setCreatedBy(req.getCreated_by());
        role.setCreatedAt(req.getCreated_at());
        role.setUpdatedBy(req.getUpdated_by());
        role.setUpdatedAt(req.getUpdated_at());*/

//        entity.setUpdater(actor.getId(), actor.getUsername());


        // Save
        PatientEntity patientEntity = patientRepository.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);
        return ResEither.value(patientEntity);
    }



    @Transactional
    public PatientDetails updateActiveStatus(CurrentStaff actor, UpdateActivatableReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));
        if (req.getIsActive() == null) throw HttpException.badRequest(ms.get(MError.field_required, "isActive"));

        // Fetch patient
        PatientEntity entity = patientRepository
                .findByFacilityIdAndBranchIdAndPatientId(actor.getFacilityId(), actor.getBranchId(), req.getId())
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MPatientMgmt.patient_not_found_title),
                        ms.get(MPatientMgmt.patient_not_found_details)
                ));

        // Clone for Audit
        PatientEntity oldEntity = entity.clone();

        // Check if status change is needed
        if (entity.getIsActive() != null && entity.getIsActive().equals(req.getIsActive())) {
            // No change needed, return current state
            return patientHelperService.buildPateientDetail(entity);
        }

        // Update status
        LocalDateTime now = LocalDateTime.now();
        entity.setIsActive(req.getIsActive());

        if (Boolean.TRUE.equals(req.getIsActive())) {
            // Activating the patient
//            entity.setActivatedAt(now);
            entity.setInactivatedAt(null);
            entity.setInactivatedReason(null);
        } else {
            // Deactivating the patient
            entity.setInactivatedAt(now);
            entity.setInactivatedReason(StringUtils.trimToNull(req.getInactivatedReason()));
            // Keep activatedAt as is
        }

//        entity.setUpdater(actor.getId());

        // Save
        PatientEntity updated = patientRepository.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(updated, oldEntity, actor);

        return patientHelperService.buildPateientDetail(updated);
    }


}
