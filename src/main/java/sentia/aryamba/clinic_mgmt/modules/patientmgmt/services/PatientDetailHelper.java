package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;


/**
 * Responsible for
 * - building PatientDetails objects from PatientEntity or patientId.
 */
@Service
@RequiredArgsConstructor
public class PatientDetailHelper {

    private final PatientRepo patientRepo;
    private final StaffActorService staffActorService;
    private final StaffRepo staffRepo;
    private final BranchRepo branchRepo;
    private final RoleRepo roleRepo;

    public PatientDetails buildPatientDetailsFromId(String patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<PatientEntity> patientOpt = patientRepo.findById(patientId);
        return buildPatientDetailsFromEntity(patientOpt.orElse(null));
    }

    public PatientDetails buildPatientDetailsFromEntity(PatientEntity entity) {
        if (entity == null) {
            return null;
        }
        PatientDetails details = new PatientDetails();

        // IDs
        details.setPatientId(entity.getPatientId());
        details.setFacilityId(entity.getFacilityId());
        details.setBranchId(entity.getBranchId());

        if(entity.getBranchId() !=null ) {
            var branchEntity = branchRepo.findById(entity.getBranchId());
            if (branchEntity != null && !branchEntity.isEmpty()) {
                details.setBranchName(branchEntity.get().getName());
            }
        }
        details.setRegMode(entity.getRegMode());

        // Basic Info
        details.setHospitalNo(entity.getHospitalNo());
        details.setName(entity.getName());
        details.setDob(entity.getDob());
        details.setAgeInYears(entity.getAgeInYears());
        details.setAgeInMonths(entity.getAgeInMonths());
        details.setProfilePictureUrl(entity.getProfilePictureUrl());
        details.setOccupation(entity.getOccupation());

        // Contact Details
        details.setPhone(entity.getPhone());
        details.setPhoneSecondary(entity.getPhoneSecondary());
        details.setWhatsappNo(entity.getWhatsappNo());
        details.setEmail(entity.getEmail());

        // Address Details
        details.setAddressLine1(entity.getAddressLine1());
        details.setAddressLine2(entity.getAddressLine2());
        details.setCity(entity.getCity());
        details.setState(entity.getState());
        details.setCountry(entity.getCountry());
        details.setPincode(entity.getPincode());

        // Husband Details
        details.setHusbandName(entity.getHusbandName());
        details.setHusbandOccupation(entity.getHusbandOccupation());
        details.setHusbandBloodGroup(entity.getHusbandBloodGroup());
        details.setHusbandBloodRhFactor(entity.getHusbandBloodRhFactor());

        // Medical Details
        details.setBloodGroup(entity.getBloodGroup());
        details.setBloodRhFactor(entity.getBloodRhFactor());
        details.setMenstrualCycle(entity.getMenstrualCycle());
        details.setHasRisks(entity.getHasRisks());
        details.setRiskFactors(entity.getRiskFactors());
        details.setPlanOfManagement(entity.getPlanOfManagement());
        details.setBasicComments(entity.getBasicComments());
        details.setPregnancyStatus(entity.getPregnancyStatus());
        details.setConsultantIncharge(entity.getConsultantIncharge());

        // Emergency Contact
        details.setEmergencyContactName(entity.getEmergencyContactName());
        details.setEmergencyContactRelationship(entity.getEmergencyContactRelationship());
        details.setEmergencyContactPhone(entity.getEmergencyContactPhone());

        // Status
        details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());

        if (entity.getAccountCreatedBy() != null && entity.getAccountCreatedBy().trim().length() > 0) {
            details.setAccountCreatedBy(entity.getAccountCreatedBy());
        } else if (entity.getCreatedBy() != null) {
            try {
                Long createdBy = Long.parseLong(entity.getCreatedBy());
                var staffEntityOpt = staffRepo.findById(createdBy);
                if (staffEntityOpt.isPresent()) {
                    var staff = staffEntityOpt.get();
                    var roleEntityOpt = roleRepo.findById(staff.getRoleId());
                    String roleName = roleEntityOpt.map(role -> " - " + role.getName()).orElse("");
                    details.setAccountCreatedBy(staff.getFullName() + roleName);
                } else {
                    details.setAccountCreatedBy(entity.getCreatedBy());
                }
            } catch (NumberFormatException e) {
                // createdBy is not a number (e.g. self-registered patient ID), use as is
                details.setAccountCreatedBy(entity.getCreatedBy());
            }
        }
        details.setSalutation(entity.getSalutation());
        details.setMaritalStatus(entity.getMarriageStatus());
        details.setAgree(entity.getAgree());
        details.setAuthorize(entity.getAuthorize());
        details.setRegDate(entity.getRegDate());
        details.setRegTime(entity.getRegTime());
        details.setOpPlusPlus(entity.getOpPlusPlus());

        // Audit Info
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        String createdById = entity.getCreatedBy();
        String updatedById = entity.getUpdatedBy();

        Set<String> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        /*var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/ //TO-DO

        return details;
    }
}
