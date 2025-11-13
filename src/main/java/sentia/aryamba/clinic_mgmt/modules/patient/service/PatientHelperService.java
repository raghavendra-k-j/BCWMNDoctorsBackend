package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientRegDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PatientHelperService {

    private final PatientRepository patientRepository;
    private final StaffActorService staffActorService;


    public PatientRegDetails buildPateientDetail(Patient patient) {
        if (patient == null) {
            return null;
        }

        final Long createdId = patient.getCreatedBy();
        final Long updatedId = patient.getUpdatedBy();

        // Collect unique, non-null actor IDs
        Set<Long> actorIds = new HashSet<>(2);
        if (createdId != null) actorIds.add(createdId);
        if (updatedId != null) actorIds.add(updatedId);

        // Fetch actors only if needed
        Map<Long, StaffActor> actorsMap = actorIds.isEmpty()
                ? Collections.emptyMap()
                : staffActorService.findAllByIds(actorIds);

        // Resolve creator/updater with null guards; reuse lookup if IDs are equal
        StaffActor creator = (createdId != null) ? actorsMap.get(createdId) : null;
        StaffActor updater = (updatedId != null)
                ? (Objects.equals(updatedId, createdId) ? creator : actorsMap.get(updatedId))
                : null;

        PatientRegDetails detail = new PatientRegDetails();
        detail.setId(patient.getId());

        detail.setWomanId(patient.getWomanId());
        detail.setFacilityId(patient.getFacilityId());
        detail.setBranchId(patient.getBranchId());
        detail.setUserId(patient.getUserId());
        detail.setWomanName(patient.getWomanName());
        detail.setPhotoUrl(patient.getPhotoUrl());
        detail.setHospitalNo(patient.getHospitalNo());

        detail.setDob(patient.getDob());
        detail.setAge(patient.getAge());
        detail.setOccupation(patient.getOccupation());
        detail.setAddressLine1(patient.getAddressLine1());
        detail.setAddressLine2(patient.getAddressLine2());
        detail.setPincode(patient.getPincode());
        detail.setCity(patient.getCity());

        detail.setState(patient.getState());
        detail.setCountry(patient.getCountry());
        detail.setPhonePrimary(patient.getPhonePrimary());
        detail.setPhoneSecondary(patient.getPhoneSecondary());
        detail.setWhatsappNo(patient.getWhatsappNo());
        detail.setEmail(patient.getEmail());
        detail.setBloodGroup(patient.getBloodGroup());


        detail.setBloodRhFactor(patient.getBloodRhFactor());
        detail.setHusbandName(patient.getHusbandName());
        detail.setHusbandOccupation(patient.getHusbandOccupation());
        detail.setHusbandBloodGroup(patient.getHusbandBloodGroup());
        detail.setEmergencyContactNo(patient.getEmergencyContactNo());
        detail.setEmergencyContactName(patient.getEmergencyContactName());
        detail.setEmergencyRelationship(patient.getEmergencyRelationship());

        detail.setAllergies(patient.getAllergies());
        detail.setRegRiskFactors(patient.getRegRiskFactors());
        detail.setWomanAllrisks(patient.getWomanAllrisks());
        detail.setPlanOfManagement(patient.getPlanOfManagement());
        detail.setPregnancyStatus(patient.getPregnancyStatus());
        detail.setMensturalCycle(patient.getMensturalCycle());
        detail.setWeight(patient.getWeight());
        detail.setHeight(patient.getHeight());
        detail.setBasicComments(patient.getBasicComments());
        detail.setConsultantIncharge(patient.getConsultantIncharge());

        detail.setWomanTACAccept(patient.getWomanTACAccept());
        detail.setTACAcceptedat(patient.getTACAcceptedat());
        detail.setWomanIsactive(patient.getWomanIsactive());
        detail.setInactivatedAt(patient.getInactivatedAt());
        detail.setInactivatedReason(patient.getInactivatedReason());


        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }

}
