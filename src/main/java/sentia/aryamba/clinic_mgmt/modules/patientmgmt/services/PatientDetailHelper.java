package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PatientDetailHelper {

    private final PatientRepo patientRepo;
    private final StaffActorService staffActorService;

    public PatientDetails buildScopedPatientDetails(Long facilityId, Long branchId, Long patientId) {
        if (facilityId == null || branchId == null || patientId == null) {
            return null;
        }
        Optional<PatientEntity> patientOpt =
                patientRepo.findByFacilityIdAndBranchIdAndPatientId(facilityId, branchId, patientId);
        return patientOpt.map(this::mapToPatientDetails).orElse(null);
    }

    public PatientDetails buildPatientDetailsFromId(Long patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<PatientEntity> patientOpt = patientRepo.findById(patientId);
        return patientOpt.map(this::mapToPatientDetails).orElse(null);
    }

    private PatientDetails mapToPatientDetails(PatientEntity patient) {
        PatientDetails details = new PatientDetails();

        details.setPatientId(patient.getPatientId());
        details.setFacilityId(patient.getFacilityId());
        details.setBranchId(patient.getBranchId());

        details.setHospitalNo(patient.getHospitalNo());
        details.setName(patient.getName());
        details.setDob(patient.getDob());
        details.setAge(patient.getAge());
        details.setProfilePictureUrl(patient.getProfilePictureUrl());
        details.setOccupation(patient.getOccupation());

        details.setPhone(patient.getPhone());
        details.setPhoneSecondary(patient.getPhoneSecondary());
        details.setWhatsappNumber(patient.getWhatsappNumber());
        details.setEmail(patient.getEmail());

        details.setAddressLine1(patient.getAddressLine1());
        details.setAddressLine2(patient.getAddressLine2());
        details.setCity(patient.getCity());
        details.setState(patient.getState());
        details.setCountry(patient.getCountry());
        details.setPincode(patient.getPincode());

        details.setBloodGroup(patient.getBloodGroup());
        details.setBloodRhFactor(patient.getBloodRhFactor());

        details.setHeight(patient.getHeight());
        details.setWeight(patient.getWeight());

        details.setHusbandName(patient.getHusbandName());
        details.setHusbandOccupation(patient.getHusbandOccupation());
        details.setHusbandBloodGroup(patient.getHusbandBloodGroup());
        details.setHusbandBloodRhFactor(patient.getHusbandBloodRhFactor());

        details.setEmergencyContactName(patient.getEmergencyContactName());
        details.setEmergencyContactRelationship(patient.getEmergencyContactRelationship());
        details.setEmergencyContactPhone(patient.getEmergencyContactPhone());

        details.setAllergies(patient.getAllergies());
        details.setRiskFactors(patient.getRiskFactors());
        details.setPlanOfManagement(patient.getPlanOfManagement());
        details.setComments(patient.getComments());

        details.setTacAccepted(patient.getTacAccepted());
        details.setTacAcceptedAt(patient.getTacAcceptedAt());

        details.setIsActive(patient.getIsActive());
        details.setInactivatedAt(patient.getInactivatedAt());
        details.setInactivatedReason(patient.getInactivatedReason());

        details.setCreatedAt(patient.getCreatedAt());
        details.setUpdatedAt(patient.getUpdatedAt());

        Long createdById = patient.getCreatedBy();
        Long updatedById = patient.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);

        return details;
    }
}
