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
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.DoctorProfileSetupData;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

/**
 * Completes account setup once all required steps are done.
 * This service is the handoff point from temporary setup state into the real
 * staff, patient, and doctor records.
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
    private final AccountSetupVerificationIdentifierPolicyService accountSetupVerificationIdentifierPolicyService;

    /**
     * Finalizes account setup by copying temporary values onto the real staff or
     * patient record and then deactivating the setup entity.
     */
    @Transactional
    public void completeAccountSetup(@NotBlank String accountSetupId) {
        AccountSetupEntity accountSetup = accountSetupStateService.requireActiveAccountSetupEntity(accountSetupId);

        AccountSetupStep currentStep = accountSetupStateService.getCurrentAccountStep(accountSetupId);
        if (!AccountSetupStep.COMPLETED.equals(currentStep)) {
            String errorMsg = String.format("Cannot complete account setup. Current step: %s", currentStep);
            throw new AccountSetupCompletionException(errorMsg);
        }

        if (UserType.STAFF.equals(accountSetup.getUserType())) {
            completeStaffAccountSetup(accountSetup);
        } else if (UserType.PATIENT.equals(accountSetup.getUserType())) {
            completePatientAccountSetup(accountSetup);
        }

        accountSetup.setIsActive(false);
        accountSetupRepo.save(accountSetup);

        log.debug("Account setup completed for accountSetupId: {}, userType: {}", accountSetupId, accountSetup.getUserType());
    }

    /**
     * Applies the collected account-setup data to the final staff record.
     */
    private void completeStaffAccountSetup(AccountSetupEntity accountSetup) {
        Long staffId = Long.valueOf(accountSetup.getUserId());

        StaffEntity staff = staffRepo.findByFacilityIdAndStaffId(accountSetup.getFacilityId(), staffId).orElseThrow();
        StaffEntity oldStaff = staff.clone();

        validateFinalIdentifiers(accountSetup);

        staff.setPasswordHash(accountSetup.getTempPasswordHash());
        staff.setEmail(accountSetup.getEmail());
        staff.setPhone(accountSetup.getPhone());
        staff.setIsEmailVerified(accountSetup.getEmailVerifiedAt() != null);
        staff.setEmailVerifiedAt(accountSetup.getEmailVerifiedAt());
        staff.setEmailVerificationSkippedAt(accountSetup.getEmailVerificationSkippedAt());
        staff.setIsPhoneVerified(accountSetup.getPhoneVerifiedAt() != null);
        staff.setPhoneVerifiedAt(accountSetup.getPhoneVerifiedAt());
        staff.setPhoneVerificationSkippedAt(accountSetup.getPhoneVerificationSkippedAt());

        staff.setConsentAccepted(true);
        staff.setConsentAcceptedAt(accountSetup.getPasswordSetupCompletedAt());
        staff.setAccountSetupCompleted(true);
        staff.setUpdatedAt(LocalDateTime.now());

        RoleType roleType = accountSetupStateService.getRoleType(staff);

        if (accountSetup.getDoctorProfileSetupCompletedAt() != null && RoleType.DOCTOR.equals(roleType)) {
            updateDoctorProfile(accountSetup, staffId);
        }

        staffRepo.save(staff);
        auditHelperService.auditUpdates(staff, oldStaff, UserType.STAFF, staffId.toString());

        log.debug("Staff account setup completed for staffId: {}", staffId);
    }

    /**
     * Applies the collected account-setup data to the final patient record.
     */
    private void completePatientAccountSetup(AccountSetupEntity accountSetup) {
        PatientEntity patient = patientRepo.findById(accountSetup.getUserId()).orElseThrow();
        PatientEntity oldPatient = patient.clone();

        validateFinalIdentifiers(accountSetup);

        patient.setPasswordHash(accountSetup.getTempPasswordHash());
        patient.setEmail(accountSetup.getEmail());
        patient.setPhone(accountSetup.getPhone());
        patient.setIsEmailVerified(accountSetup.getEmailVerifiedAt() != null);
        patient.setEmailVerifiedAt(accountSetup.getEmailVerifiedAt());
        patient.setEmailVerificationSkippedAt(accountSetup.getEmailVerificationSkippedAt());
        patient.setIsPhoneVerified(accountSetup.getPhoneVerifiedAt() != null);
        patient.setPhoneVerifiedAt(accountSetup.getPhoneVerifiedAt());
        patient.setPhoneVerificationSkippedAt(accountSetup.getPhoneVerificationSkippedAt());

        patient.setConsentAccepted(true);
        patient.setConsentAcceptedAt(accountSetup.getPasswordSetupCompletedAt());
        patient.setAccountSetupCompleted(true);
        patient.setUpdatedAt(LocalDateTime.now());

        patientRepo.save(patient);
        auditHelperService.auditUpdates(patient, oldPatient, UserType.PATIENT, patient.getPatientId());

        log.debug("Patient account setup completed for patientId: {}", patient.getPatientId());
    }

    /**
     * Copies temporary doctor-profile values onto the persisted doctor record.
     */
    private void updateDoctorProfile(AccountSetupEntity accountSetup, Long staffId) {
        DoctorEntity doctor = doctorRepo.findById(staffId).orElseThrow();
        DoctorEntity oldDoctor = doctor.clone();

        DoctorProfileSetupData profileData = objectMapper.convertValue(
                accountSetup.getTempDoctorProfileData(),
                DoctorProfileSetupData.class
        );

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

        doctorRepo.save(doctor);
        auditHelperService.auditUpdates(doctor, oldDoctor, UserType.STAFF, staffId.toString());

        log.debug("Doctor profile setup completed for staffId: {}", staffId);
    }

    /**
     * Re-checks identifier uniqueness just before completion so a late collision
     * cannot silently overwrite another user's email or phone.
     */
    private void validateFinalIdentifiers(AccountSetupEntity accountSetup) {
        accountSetupVerificationIdentifierPolicyService.validateIdentifierAvailabilityForCompletion(
                accountSetup,
                VerificationMode.EMAIL,
                accountSetup.getEmail()
        );
        accountSetupVerificationIdentifierPolicyService.validateIdentifierAvailabilityForCompletion(
                accountSetup,
                VerificationMode.PHONE,
                accountSetup.getPhone()
        );
    }
}
