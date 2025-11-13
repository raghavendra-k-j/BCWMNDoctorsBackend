package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientRegDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PatientHelperService {

    private final PatientRepository patientRepository;
    private final StaffActorService staffActorService;


    public PatientDetails buildPateientDetail(PatientEntity patient) {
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

        PatientDetails detail = new PatientDetails();
        detail.setPatientId(patient.getPatientId());

//        detail.setWomanId(patient.getPatientId());
        detail.setFacilityId(patient.getFacilityId());
        detail.setBranchId(patient.getBranchId());
//        detail.setUserId(patient.getUserId());
        detail.setName(patient.getName());
        detail.setProfilePictureUrl(patient.getProfilePictureUrl());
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
        detail.setPhone(patient.getPhone());
        detail.setPhoneSecondary(patient.getPhoneSecondary());
        detail.setWhatsappNumber(patient.getWhatsappNumber());
        detail.setEmail(patient.getEmail());
        detail.setBloodGroup(patient.getBloodGroup());


        detail.setBloodRhFactor(patient.getBloodRhFactor());
        detail.setHusbandName(patient.getHusbandName());
        detail.setHusbandOccupation(patient.getHusbandOccupation());
        detail.setHusbandBloodGroup(patient.getHusbandBloodGroup());
        detail.setEmergencyContactPhone(patient.getEmergencyContactPhone());
        detail.setEmergencyContactName(patient.getEmergencyContactName());
        detail.setEmergencyContactRelationship(patient.getEmergencyContactRelationship());

        detail.setAllergies(patient.getAllergies());
        detail.setRiskFactors(patient.getRiskFactors());
//        detail.setWomanAllrisks(patient.getWomanAllrisks());
        detail.setPlanOfManagement(patient.getPlanOfManagement());
        detail.setPregnancyStatus(patient.getPregnancyStatus());
        detail.setMensturalCycle(patient.getMensturalCycle());
        detail.setWeight(patient.getWeight());
        detail.setHeight(patient.getHeight());
        detail.setComments(patient.getComments());
        detail.setConsultantIncharge(patient.getConsultantIncharge());

        detail.setTacAccepted(patient.getTacAccepted());
        detail.setTacAcceptedAt(patient.getTacAcceptedAt());
        detail.setIsActive(patient.getIsActive());
        detail.setTacAcceptedAt(patient.getInactivatedAt());
        detail.setInactivatedReason(patient.getInactivatedReason());


        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }

}
