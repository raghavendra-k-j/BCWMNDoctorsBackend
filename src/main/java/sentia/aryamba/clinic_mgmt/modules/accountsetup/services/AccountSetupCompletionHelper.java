package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupCompletionException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupEntityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.DoctorProfileSetupData;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

/**
 * Service for completing the account setup process.
 * Copies temporary data from AccountSetupEntity to actual StaffEntity/PatientEntity.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupCompletionHelper {

    private final AccountSetupRepo accountSetupRepo;
    private final AccountSetupStateService accountSetupStateService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final AuditHelperService auditHelperService;
    private final ObjectMapper objectMapper;
    private final RoleRepo roleRepo;

    /**
     * Completes the account setup process.
     * Copies temporary data from AccountSetupEntity to actual StaffEntity/PatientEntity.
     * For doctors, also updates DoctorEntity.
     * Marks accountSetupCompleted=true.
     * Deactivates the AccountSetupEntity.
     * <p>
     *
     * @param accountSetupId The account setup ID
     * @throws AccountSetupEntityNotFoundException if account setup not found
     * @throws AccountSetupCompletionException     if completion validation fails
     */
    @Transactional
    public void completeAccountSetup(@NotBlank String accountSetupId) {
        // Fetch active and non-expired account setup entity
        AccountSetupEntity accountSetup = accountSetupStateService.requireActiveAccountSetupEntity(accountSetupId);

        // Verify all required steps are completed using AccountSetupStep
        AccountSetupStep currentStep = accountSetupStateService.getCurrentAccountStep(accountSetupId);
        if (!AccountSetupStep.COMPLETED.equals(currentStep)) {
            String errorMsg = String.format("Cannot complete account setup. Current step: %s", currentStep);
            throw new AccountSetupCompletionException(errorMsg);
        }

        // Process based on user type
        if (UserType.STAFF.equals(accountSetup.getUserType())) {
            completeStaffAccountSetup(accountSetup);
        } else if (UserType.PATIENT.equals(accountSetup.getUserType())) {
            completePatientAccountSetup(accountSetup);
        }

        // Deactivate account setup entity
        accountSetup.setIsActive(false);
        accountSetupRepo.save(accountSetup);

        log.debug("Account setup completed for accountSetupId: {}, userType: {}", accountSetupId, accountSetup.getUserType());
    }

    /**
     * Completes staff account setup by copying temporary data from AccountSetupEntity to StaffEntity.
     * Also handles doctor profile update if the staff has a doctor role.
     */
    private void completeStaffAccountSetup(AccountSetupEntity accountSetup) {
        Long staffId = Long.valueOf(accountSetup.getUserId());
        StaffEntity staff = staffRepo.findByFacilityIdAndStaffId(accountSetup.getFacilityId(), staffId)
                .orElseThrow(() -> new AccountSetupCompletionException(
                        String.format("Staff not found with facilityId: %s and staffId: %s", accountSetup.getFacilityId(), staffId)
                ));
        StaffEntity oldStaff = staff.clone();

        // Copy password hash
        staff.setPasswordHash(accountSetup.getTempPasswordHash());

        // Mark account setup completed
        staff.setConsentAccepted(true);
        staff.setConsentAcceptedAt(accountSetup.getPasswordSetupCompletedAt());
        staff.setAccountSetupCompleted(true);
        staff.setUpdatedAt(LocalDateTime.now());

        RoleType roleType = accountSetupStateService.getRoleType(staff);

        // Handle doctor profile if applicable (completed means this is a doctor)
        if (accountSetup.getDoctorProfileSetupCompletedAt() != null && RoleType.DOCTOR.equals(roleType)) {
            updateDoctorProfile(accountSetup, staffId);
        }

        // Save and Audit
        staffRepo.save(staff);
        auditHelperService.auditUpdates(staff, oldStaff, UserType.STAFF, staffId.toString());

        log.debug("Staff account setup completed for staffId: {}", staffId);
    }

    /**
     * Completes patient account setup by copying temporary data from AccountSetupEntity to PatientEntity.
     */
    private void completePatientAccountSetup(AccountSetupEntity accountSetup) {
        PatientEntity patient = patientRepo.findById(accountSetup.getUserId())
                .orElseThrow(() -> new AccountSetupCompletionException(
                        String.format("Patient not found with ID: %s", accountSetup.getUserId())
                ));
        PatientEntity oldPatient = patient.clone();

        // Copy password hash
        patient.setPasswordHash(accountSetup.getTempPasswordHash());

        // Mark account setup completed
        patient.setConsentAccepted(true);
        patient.setConsentAcceptedAt(accountSetup.getPasswordSetupCompletedAt());
        patient.setAccountSetupCompleted(true);
        patient.setUpdatedAt(LocalDateTime.now());

        // Save and audit using user's own identity
        patientRepo.save(patient);
        auditHelperService.auditUpdates(patient, oldPatient, UserType.PATIENT, patient.getPatientId());

        log.debug("Patient account setup completed for patientId: {}", patient.getPatientId());
    }

    /**
     * Updates the doctor profile based on already validated temporary data stored in AccountSetupEntity.
     */
    private void updateDoctorProfile(AccountSetupEntity accountSetup, Long staffId) {
        DoctorEntity doctor = doctorRepo.findById(staffId)
                .orElseThrow(() -> new AccountSetupCompletionException(
                        String.format("Doctor not found with ID: %s", staffId)
                ));
        DoctorEntity oldDoctor = doctor.clone();

        // Convert JSON Map back to DTO
        DoctorProfileSetupData profileData = objectMapper.convertValue(
                accountSetup.getTempDoctorProfileData(),
                DoctorProfileSetupData.class
        );

        // Update doctor profile fields
        doctor.setStaffId(staffId);
        doctor.setQualification(profileData.getQualification());
        doctor.setSpeciality(profileData.getSpeciality());
        doctor.setRegistrationNo(profileData.getRegistrationNo());
        doctor.setCareerStartDate(profileData.getCareerStartDate());
        doctor.setYearsOfExperience(DateFns.years(profileData.getCareerStartDate()));
        doctor.setRegistrationCertificateUrl(profileData.getRegistrationCertificateUrl());
        doctor.setDigitalSignatureUrl(profileData.getDigitalSignatureUrl());
        doctor.setDoctorProfileCompleted(true);
        doctor.setUpdatedAt(LocalDateTime.now());

        // Save and Audit
        doctorRepo.save(doctor);
        auditHelperService.auditUpdates(doctor, oldDoctor, UserType.STAFF, staffId.toString());

        log.debug("Doctor profile setup completed for staffId: {}", staffId);
    }
}