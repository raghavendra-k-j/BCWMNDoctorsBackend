package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.EmailVerificationPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.EmailVerificationState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.PhoneVerificationPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.PhoneVerificationState;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class VerificationHelperService {

    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    //#region Phone and Email Verification Policy

    /**
     * Retrieves the phone verification policy for a given facility and user type.
     */
    public PhoneVerificationPolicy getPhoneVerificationPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        boolean required, enabled;
        List<PhoneOtpChannel> otpChannels;
        PhoneOtpChannel defaultOtpChannel;
        if (userType.isStaff()) {
            required = identityAccessConfigHelper.getStaffPhoneVerificationEnabled(facilityId);
            enabled = identityAccessConfigHelper.getStaffPhoneVerificationRequired(facilityId);
            otpChannels = identityAccessConfigHelper.getStaffPhoneVerificationOtpChannels(facilityId);
            defaultOtpChannel = identityAccessConfigHelper.getStaffPhoneVerificationDefaultOtpChannel(facilityId);
        } else {
            required = identityAccessConfigHelper.getPatientPhoneVerificationEnabled(facilityId);
            enabled = identityAccessConfigHelper.getPatientPhoneVerificationRequired(facilityId);
            otpChannels = identityAccessConfigHelper.getPatientPhoneVerificationOtpChannels(facilityId);
            defaultOtpChannel = identityAccessConfigHelper.getPatientPhoneVerificationDefaultOtpChannel(facilityId);
        }
        int otpResentIntervalSeconds = identityAccessConfigHelper.getPhoneVerificationOtpResentIntervalSeconds(facilityId);
        return new PhoneVerificationPolicy(
                enabled,
                required,
                otpChannels,
                defaultOtpChannel,
                otpResentIntervalSeconds
        );
    }


    /**
     * Retrieves the email verification policy for a given facility and user type.
     */
    public EmailVerificationPolicy getEmailVerificationPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        boolean required, enabled;
        if (userType.isStaff()) {
            required = identityAccessConfigHelper.getStaffEmailVerificationEnabled(facilityId);
            enabled = identityAccessConfigHelper.getStaffEmailVerificationRequired(facilityId);
        } else {
            required = identityAccessConfigHelper.getPatientEmailVerificationEnabled(facilityId);
            enabled = identityAccessConfigHelper.getPatientEmailVerificationRequired(facilityId);
        }
        int otpResentIntervalSeconds = identityAccessConfigHelper.getPhoneVerificationOtpResentIntervalSeconds(facilityId);
        return new EmailVerificationPolicy(
                enabled,
                required,
                otpResentIntervalSeconds
        );
    }
    //#endregion

    //#region Email and Phone Verification State

    /**
     * Retrieves the email verification status for a given patient.
     */
    public EmailVerificationState getPatientEmailVerificationState(@NotNull Long patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow();
        return getPatientEmailVerificationState(patient);
    }

    /**
     * Retrieves the email verification status for a given patient.
     */
    public EmailVerificationState getPatientEmailVerificationState(@NotNull PatientEntity patient) {
        EmailVerificationState state = new EmailVerificationState();
        state.setEmail(patient.getEmail());
        state.setIsVerified(Boolean.TRUE.equals(patient.getIsEmailVerified()));
        state.setIsSkipped(patient.getEmailVerificationSkippedAt() != null);
        return state;
    }

    /**
     * Retrieves the email verification status for a given staff member.
     */
    public EmailVerificationState getStaffEmailVerificationState(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
        return getStaffEmailVerificationState(staff);
    }

    /**
     * Retrieves the email verification status for a given staff member.
     */
    public EmailVerificationState getStaffEmailVerificationState(@NotNull StaffEntity staff) {
        EmailVerificationState state = new EmailVerificationState();
        state.setEmail(staff.getEmail());
        state.setIsVerified(Boolean.TRUE.equals(staff.getIsEmailVerified()));
        state.setIsSkipped(staff.getEmailVerificationSkippedAt() != null);
        return state;
    }

    /**
     * Retrieves the phone verification status for a given patient.
     */
    public PhoneVerificationState getPatientPhoneVerificationState(@NotNull Long patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow();
        return getPatientPhoneVerificationState(patient);
    }

    /**
     * Retrieves the phone verification status for a given patient.
     */
    public PhoneVerificationState getPatientPhoneVerificationState(@NotNull PatientEntity patient) {
        PhoneVerificationState state = new PhoneVerificationState();
        state.setPhone(patient.getPhone());
        state.setIsVerified(Boolean.TRUE.equals(patient.getIsPhoneVerified()));
        state.setIsSkipped(patient.getPhoneVerificationSkippedAt() != null);
        return state;
    }

    /**
     * Retrieves the phone verification status for a given staff member.
     */
    public PhoneVerificationState getStaffPhoneVerificationState(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
        return getStaffPhoneVerificationState(staff);
    }

    /**
     * Retrieves the phone verification status for a given staff member.
     */
    public PhoneVerificationState getStaffPhoneVerificationState(@NotNull StaffEntity staff) {
        PhoneVerificationState state = new PhoneVerificationState();
        state.setPhone(staff.getPhone());
        state.setIsVerified(Boolean.TRUE.equals(staff.getIsPhoneVerified()));
        state.setIsSkipped(staff.getPhoneVerificationSkippedAt() != null);
        return state;
    }
    //#endregion

}
