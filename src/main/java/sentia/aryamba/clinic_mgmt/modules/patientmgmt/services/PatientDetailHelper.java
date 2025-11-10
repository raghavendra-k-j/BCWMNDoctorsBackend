package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientDetailHelper {

    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;

    public PatientDetails buildScopedPatientDetails(Long facilityId, Long branchId, Long id) {
        if (facilityId == null || branchId == null || id == null) {
            return null;
        }

        Optional<PatientEntity> patientOpt = patientRepo.findByFacilityIdAndBranchIdAndId(facilityId, branchId, id);
        if (patientOpt.isEmpty()) {
            return null;
        }

        PatientEntity patient = patientOpt.get();
        return mapToPatientDetails(patient);
    }

    public PatientDetails buildPatientDetailsFromId(Long id) {
        if (id == null) {
            return null;
        }

        Optional<PatientEntity> patientOpt = patientRepo.findById(id);
        if (patientOpt.isEmpty()) {
            return null;
        }

        PatientEntity patient = patientOpt.get();
        return mapToPatientDetails(patient);
    }

    private PatientDetails mapToPatientDetails(PatientEntity patient) {
        PatientDetails details = new PatientDetails();
        details.setId(patient.getId());
        details.setFacilityId(patient.getFacilityId());
        details.setBranchId(patient.getBranchId());
        details.setName(patient.getName());
        details.setPhotoUrl(patient.getPhotoUrl());
        details.setHospitalNo(patient.getHospitalNo());
        details.setDob(patient.getDob());
        details.setAge(patient.getAge());
        details.setOccupation(patient.getOccupation());
        details.setAddressLine1(patient.getAddressLine1());
        details.setAddressLine2(patient.getAddressLine2());
        details.setPincode(patient.getPincode());
        details.setCity(patient.getCity());
        details.setState(patient.getState());
        details.setCountry(patient.getCountry());
        details.setPhonePrimary(patient.getPhonePrimary());
        details.setPhoneSecondary(patient.getPhoneSecondary());
        details.setWhatsappNo(patient.getWhatsappNo());
        details.setEmail(patient.getEmail());
        details.setTacAccept(patient.getTacAccept());
        details.setTacAcceptedAt(patient.getTacAcceptedAt());
        details.setIsActive(patient.getIsActive());
        details.setActivatedAt(patient.getActivatedAt());
        details.setInactivatedAt(patient.getInactivatedAt());
        details.setInactivatedReason(patient.getInactivatedReason());
        details.setCreatedAt(patient.getCreatedAt());
        details.setUpdatedAt(patient.getUpdatedAt());

        // Fetch creator and updater
        if (patient.getCreatedById() != null) {
            Optional<StaffActor> creatorOpt = staffRepo.findStaffActorById(patient.getCreatedById());
            details.setCreator(creatorOpt.orElse(null));
        }
        if (patient.getUpdatedById() != null) {
            Optional<StaffActor> updaterOpt = staffRepo.findStaffActorById(patient.getUpdatedById());
            details.setUpdater(updaterOpt.orElse(null));
        }

        return details;
    }
}