package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ConsentDocument;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.legaldocs.services.ConsentAcceptanceService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordChangeRequirementService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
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
 * Responsible for
 * - Creating account setup entity for new staff members and patients.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class AccountSetupHelper {

    private final UIDService uidService;
    private final IDAConfigHelper idaHelper;
    private final VerificationHelperService verificationHelperService;
    private final ConsentAcceptanceService consentAcceptanceService;
    private final PasswordChangeRequirementService passwordChangeRequirementService;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final DoctorRepo doctorRepo;
    private final StaffConfig staffConfig;


    public AccountSetupEntity createAccountSetupEntity(@NotNull Long createdBy, @NotNull Long facilityId, Long staffId, String patientId) {
        int expiryMinutes = 5;
        LocalDateTime now = LocalDateTime.now();
        AccountSetupEntity accountSetupEntity = new AccountSetupEntity();
        accountSetupEntity.setFacilityId(facilityId);
        accountSetupEntity.setStaffId(staffId);
        accountSetupEntity.setPatientId(patientId);
        accountSetupEntity.setToken(uidService.generateUID());
        accountSetupEntity.setExpiresAt(now.plusMinutes(expiryMinutes));
        accountSetupEntity.setCreatedBy(createdBy);
        return accountSetupEntity;
    }


    //#region Account Setup Policy

    /**
     * Retrieves the account setup policy for a given facility and user type.
     */
    public AccountSetupPolicy getAccountSetupPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        ConsentDocument consentDocument = getConsentDocument(facilityId, userType);
        PhoneVerificationPolicy phoneVerification = verificationHelperService.getPhoneVerificationPolicy(facilityId, userType);
        EmailVerificationPolicy emailVerification = verificationHelperService.getEmailVerificationPolicy(facilityId, userType);
        DoctorProfileSetupPolicy doctorProfileSetup = null;
        if (userType.isStaff()) {
            doctorProfileSetup = getDoctorProfileSetupPolicy(facilityId);
        }
        AccountSetupPolicy accountSetupPolicy = new AccountSetupPolicy();
        accountSetupPolicy.setConsentDocument(consentDocument);
        accountSetupPolicy.setPhoneVerification(phoneVerification);
        accountSetupPolicy.setEmailVerification(emailVerification);
        accountSetupPolicy.setDoctorProfileSetup(doctorProfileSetup);
        return accountSetupPolicy;
    }
    //#endregion


    //#region Doctor Profile Setup Policy

    /**
     * Retrieves the doctor profile setup policy for a given facility id.
     */
    public DoctorProfileSetupPolicy getDoctorProfileSetupPolicy(@NotNull Long facilityId) {
        DoctorProfileSetupPolicy policy = new DoctorProfileSetupPolicy();
        policy.setEnabled(idaHelper.isDoctorProfileSetupEnabled(facilityId));
        policy.setRequired(idaHelper.isDoctorProfileSetupRequired(facilityId));

        policy.setRegistrationCertificateRequired(idaHelper.isDoctorProfileSetupCertificateRequired(facilityId));
        policy.setDigitalSignatureAllowedExtensions(staffConfig.getDigitalSignatureAllowedExtensions().stream().toList());
        policy.setDigitalSignatureMaxFileSizeInBytes(idaHelper.getDoctorSignatureMaxFileSizeBytes(facilityId));

        policy.setDigitalSignatureRequired(idaHelper.isDoctorProfileSetupSignatureRequired(facilityId));
        policy.setRegistrationCertificateAllowedExtensions(staffConfig.getRegistrationCertificateAllowedExtensions().stream().toList());
        policy.setRegistrationCertificateMaxFileSizeInBytes(idaHelper.getDoctorCertificateMaxFileSizeBytes(facilityId));
        policy.setDigitalSignatureAspectRatio(idaHelper.getDoctorSignatureAspectRatio(facilityId));
        return policy;
    }
    //#endregion


    //#region Get Consent Document

    /**
     * Retrieves the consent document for a given facility and user type.
     */
    public ConsentDocument getConsentDocument(@NotNull Long facilityId, @NotNull UserType userType) {
        if (userType.isStaff()) {
            return idaHelper.getStaffConsentDocument(facilityId);
        }
        if (userType.isPatient()) {
            return idaHelper.getPatientConsentDocument(facilityId);
        }
        throw new UnsupportedOperationException("Unsupported user type: " + userType);
    }
    //#endregion


    //#region AccountSetupStatus Setup Status

    /**
     * Get Doctor Profile Setup Status for Role
     */
    public DoctorProfileSetupState getDoctorProfileSetupStatusForRole(@NotNull Long staffId, @NotNull Long roleId) {
        RoleEntity roleEntity = roleRepo.findById(roleId).orElseThrow(() -> new DataInConsistentException("Role not found for id: " + roleId));
        if (RoleType.DOCTOR.equals(roleEntity.getType())) {
            DoctorEntity doctorEntity = doctorRepo.findById(staffId).orElseThrow(() -> new DataInConsistentException("Doctor entity not found for role id: " + roleId));
            DoctorProfileSetupState doctorProfileSetupState = new DoctorProfileSetupState();
            doctorProfileSetupState.setIsCompleted(Boolean.TRUE.equals(doctorEntity.getDoctorProfileCompleted()));
            doctorProfileSetupState.setIsSkipped(doctorEntity.getDoctorProfileSetupSkippedAt() != null);
            return doctorProfileSetupState;
        }
        return null;
    }

    /**
     * Get Account Setup Status for Patient
     **/
    public AccountSetupStatus getAccountSetupStatusForPatient(@NotNull String patientId) {
        PatientEntity patientEntity = patientRepo.findById((patientId)).orElseThrow();
        AccountSetupStatus accountSetupStatus = new AccountSetupStatus();
        accountSetupStatus.setConsentAcceptance(consentAcceptanceService.getConsentAcceptanceForPatient(patientEntity));
        accountSetupStatus.setPasswordChangeRequirement(passwordChangeRequirementService.getPasswordChangeRequirementForPatient(patientEntity));
        accountSetupStatus.setPhoneVerification(verificationHelperService.getPatientPhoneVerificationState(patientEntity));
        accountSetupStatus.setEmailVerification(verificationHelperService.getPatientEmailVerificationState(patientEntity));
        accountSetupStatus.setAccountSetupCompleted(Boolean.TRUE.equals(patientEntity.getAccountSetupCompleted()));
        return accountSetupStatus;
    }

    /**
     * Get Account Setup Status for Staff
     */
    public AccountSetupStatus getAccountSetupStatusForStaff(@NotNull Long staffId) {
        StaffEntity staffEntity = staffRepo.findById(staffId).orElseThrow();
        AccountSetupStatus accountSetupStatus = new AccountSetupStatus();
        accountSetupStatus.setConsentAcceptance(consentAcceptanceService.getConsentAcceptanceForStaff(staffEntity));
        accountSetupStatus.setPasswordChangeRequirement(passwordChangeRequirementService.getPasswordChangeRequirementForStaff(staffEntity));
        accountSetupStatus.setPhoneVerification(verificationHelperService.getStaffPhoneVerificationState(staffEntity));
        accountSetupStatus.setEmailVerification(verificationHelperService.getStaffEmailVerificationState(staffEntity));
        accountSetupStatus.setAccountSetupCompleted(Boolean.TRUE.equals(staffEntity.getAccountSetupCompleted()));
        accountSetupStatus.setDoctorProfileSetup(getDoctorProfileSetupStatusForRole(staffId, staffEntity.getRoleId()));
        return accountSetupStatus;
    }
    //#endregion


    //#region Recompute Account Setup Completed Status

    /**
     * Recomputes and updates account setup completed status for a patient.
     */
    @Transactional
    public void recomputeAccountSetupStatusForPatient(@NotNull String patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow();
        boolean isCompleted = computePatientAccountSetupCompleted(patient);
        if (patient.getAccountSetupCompleted() == null || patient.getAccountSetupCompleted() != isCompleted) {
            patient.setAccountSetupCompleted(isCompleted);
            patientRepo.save(patient);
        }
    }

    /**
     * Recomputes and updates account setup completed status for a staff member.
     */
    @Transactional
    public void recomputeAccountSetupStatusForStaff(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
        boolean isCompleted = computeStaffAccountSetupCompleted(staff);
        if (staff.getAccountSetupCompleted() == null || staff.getAccountSetupCompleted() != isCompleted) {
            staff.setAccountSetupCompleted(isCompleted);
            staffRepo.save(staff);
        }
    }

    public boolean computeDoctorProfileSetupStatusBasedOnValues(@NotNull DoctorEntity doctorEntity) {
        boolean qualification = StringUtils.isNotBlank(doctorEntity.getQualification());
        boolean speciality = StringUtils.isNotBlank(doctorEntity.getSpeciality());
        boolean registrationNumber = StringUtils.isNotBlank(doctorEntity.getRegistrationNo());
        boolean certificate = StringUtils.isNotBlank(doctorEntity.getRegistrationCertificateUrl());
        boolean digitalSignature = StringUtils.isNotBlank(doctorEntity.getDigitalSignatureUrl());
        return qualification && speciality && registrationNumber && certificate && digitalSignature;
    }

    private boolean computePatientAccountSetupCompleted(PatientEntity patient) {
        if (!Boolean.TRUE.equals(patient.getInitPasswordChanged())) {
            return false;
        }
        if (!isVerificationComplete(patient.getIsEmailVerified(), patient.getEmailVerificationSkippedAt())) {
            return false;
        }
        if (!isVerificationComplete(patient.getIsPhoneVerified(), patient.getPhoneVerificationSkippedAt())) {
            // TODO: Change to false when phone verification was fully added
            return true;
        }
        if (!isConsentComplete(patient.getFacilityId(), UserType.PATIENT, patient.getConsentAcceptedVersion())) {
            return false;
        }
        return true;
    }

    private boolean computeStaffAccountSetupCompleted(StaffEntity staff) {
        if (!Boolean.TRUE.equals(staff.getInitPasswordChanged())) {
            return false;
        }
        if (!isVerificationComplete(staff.getIsEmailVerified(), staff.getEmailVerificationSkippedAt())) {
            //TODO: Change to false when email verification was fully added
            return false;
        }
        if (!isVerificationComplete(staff.getIsPhoneVerified(), staff.getPhoneVerificationSkippedAt())) {
            //TODO: Change to false when phone verification was fully added
            return true;
        }
        if (!isConsentComplete(staff.getFacilityId(), UserType.STAFF, staff.getConsentAcceptedVersion())) {
            return false;
        }
        return isDoctorProfileSetupComplete(staff);
    }

    private boolean isVerificationComplete(Boolean isVerified, LocalDateTime skippedAt) {
        return Boolean.TRUE.equals(isVerified) || skippedAt != null;
    }

    private boolean isConsentComplete(Long facilityId, UserType userType, Integer userAcceptedVersion) {
        Integer currentVersion = consentAcceptanceService.getCurrentDocumentVersionForUserType(facilityId, userType);
        if (currentVersion == null) {
            return true; // No consent document configured, consider complete
        }
        return userAcceptedVersion != null;
    }

    private boolean isDoctorProfileSetupComplete(StaffEntity staff) {
        RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> new DataInConsistentException("Role not found for id: " + staff.getRoleId()));
        if (!RoleType.DOCTOR.equals(role.getType())) {
            return true;
        }
        DoctorEntity doctor = doctorRepo.findById(staff.getStaffId()).orElseThrow(() -> new DataInConsistentException("Doctor entity not found for staff id: " + staff.getStaffId()));
        return Boolean.TRUE.equals(doctor.getDoctorProfileCompleted()) || doctor.getDoctorProfileSetupSkippedAt() != null;
    }


    //#endregion


    //#region Testing Helpers

    /**
     * Resets the account setup and its related flags for testing purpose
     */
    public void resetAccountSetup(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            StaffEntity staff = staffRepo.findById(actor.getId()).orElseThrow();
            staff.setAccountSetupCompleted(Boolean.FALSE);
            staff.setInitPasswordChanged(Boolean.FALSE);
            staff.setIsEmailVerified(Boolean.FALSE);
            staff.setEmailVerificationSkippedAt(null);
            staff.setIsPhoneVerified(Boolean.FALSE);
            staff.setPhoneVerificationSkippedAt(null);
            staff.setConsentAcceptedVersion(null);
            staffRepo.save(staff);
            RoleEntity role = roleRepo.findById(staff.getRoleId()).orElseThrow(() -> new DataInConsistentException("Role not found for id: " + staff.getRoleId()));
            if (RoleType.DOCTOR.equals(role.getType())) {
                DoctorEntity doctor = doctorRepo.findById(staff.getStaffId()).orElseThrow(() -> new DataInConsistentException("Doctor entity not found for staff id: " + staff.getStaffId()));
                doctor.setDoctorProfileCompleted(Boolean.FALSE);
                doctor.setDoctorProfileSetupSkippedAt(null);
                doctorRepo.save(doctor);
            }
        } else if (actor.getType().isPatient()) {
            PatientEntity patient = patientRepo.findById(actor.getId().toString()).orElseThrow();
            patient.setAccountSetupCompleted(Boolean.FALSE);
            patient.setInitPasswordChanged(Boolean.FALSE);
            patient.setIsEmailVerified(Boolean.FALSE);
            patient.setEmailVerificationSkippedAt(null);
            patient.setIsPhoneVerified(Boolean.FALSE);
            patient.setPhoneVerificationSkippedAt(null);
            patient.setConsentAcceptedVersion(null);
            patientRepo.save(patient);
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
    }
    //#endregion

}
