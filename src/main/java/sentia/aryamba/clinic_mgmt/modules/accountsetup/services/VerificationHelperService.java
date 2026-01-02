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
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigurationHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class VerificationHelperService {

    private final IDAConfigurationHelper IDAConfigurationHelper;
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
            required = IDAConfigurationHelper.getStaffPhoneVerificationEnabled(facilityId);
            enabled = IDAConfigurationHelper.getStaffPhoneVerificationRequired(facilityId);
            otpChannels = IDAConfigurationHelper.getStaffPhoneVerificationOtpChannels(facilityId);
            defaultOtpChannel = IDAConfigurationHelper.getStaffPhoneVerificationDefaultOtpChannel(facilityId);
        } else {
            required = IDAConfigurationHelper.getPatientPhoneVerificationEnabled(facilityId);
            enabled = IDAConfigurationHelper.getPatientPhoneVerificationRequired(facilityId);
            otpChannels = IDAConfigurationHelper.getPatientPhoneVerificationOtpChannels(facilityId);
            defaultOtpChannel = IDAConfigurationHelper.getPatientPhoneVerificationDefaultOtpChannel(facilityId);
        }
        PhoneVerificationPolicy policy = new PhoneVerificationPolicy();
        policy.setEnabled(enabled);
        policy.setRequired(required);
        policy.setOtpChannels(otpChannels);
        policy.setDefaultOtpChannel(defaultOtpChannel);
        policy.setOtpLength(OtpGenerator.OTP_LENGTH);
        return policy;
    }


    /**
     * Retrieves the email verification policy for a given facility and user type.
     */
    public EmailVerificationPolicy getEmailVerificationPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        boolean required, enabled;
        if (userType.isStaff()) {
            required = IDAConfigurationHelper.getStaffEmailVerificationEnabled(facilityId);
            enabled = IDAConfigurationHelper.getStaffEmailVerificationRequired(facilityId);
        } else {
            required = IDAConfigurationHelper.getPatientEmailVerificationEnabled(facilityId);
            enabled = IDAConfigurationHelper.getPatientEmailVerificationRequired(facilityId);
        }
        EmailVerificationPolicy policy = new EmailVerificationPolicy();
        policy.setEnabled(enabled);
        policy.setRequired(required);
        policy.setOtpLength(OtpGenerator.OTP_LENGTH);
        return policy;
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
