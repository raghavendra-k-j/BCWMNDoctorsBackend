package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;

import java.time.LocalDateTime;

/**
 * Service for handling identity verification (email/phone) during onboarding.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class IdentityVerificationService {

    private final VerificationService verificationService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final AuthConfigHelper authConfigHelper;

    /**
     * Initiates email verification for a user.
     */
    @Transactional
    public InitiateVerificationRes initiateEmailVerification(
            @Valid RequestMetadata metadata,
            @Valid InitiateEmailVerificationReq req) {

        Long facilityId = req.getFacilityId();
        String email = getUserEmail(req.getUserType(), req.getUserId());

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("User does not have an email address configured.");
        }

        // Get configuration
        int rateLimitWindow = authConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
        int maxAttempts = authConfigHelper.getVerificationMaxAttempts(facilityId);
        int expiryMinutes = authConfigHelper.getVerificationExpiryMinutes(facilityId);
        int otpLength = authConfigHelper.getVerificationOtpLength(facilityId);

        // Build verification request
        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
        verifyReq.setFacilityId(facilityId);
        verifyReq.setEmail(email);
        verifyReq.setPhone(null);
        verifyReq.setOtpChannel(OtpChannel.EMAIL);
        verifyReq.setVerificationIntent(VerificationIntent.EMAIL_VERIFICATION);
        verifyReq.setIpAddress(metadata.getIpAddress());
        verifyReq.setUserAgent(metadata.getUserAgent());
        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
        verifyReq.setMaxAttempts(maxAttempts);
        verifyReq.setExpiryMinutes(expiryMinutes);
        verifyReq.setOtpLength(otpLength);

        return verificationService.initiateVerification(verifyReq);
    }

    /**
     * Initiates phone verification for a user.
     */
    @Transactional
    public InitiateVerificationRes initiatePhoneVerification(
            @Valid RequestMetadata metadata,
            @Valid InitiatePhoneVerificationReq req) {

        Long facilityId = req.getFacilityId();
        String phone = getUserPhone(req.getUserType(), req.getUserId());

        if (phone == null || phone.isBlank()) {
            throw new IllegalStateException("User does not have a phone number configured.");
        }

        // Get configuration
        int rateLimitWindow = authConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
        int maxAttempts = authConfigHelper.getVerificationMaxAttempts(facilityId);
        int expiryMinutes = authConfigHelper.getVerificationExpiryMinutes(facilityId);
        int otpLength = authConfigHelper.getVerificationOtpLength(facilityId);

        // Build verification request
        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
        verifyReq.setFacilityId(facilityId);
        verifyReq.setEmail(null);
        verifyReq.setPhone(phone);
        verifyReq.setOtpChannel(req.getChannel());
        verifyReq.setVerificationIntent(VerificationIntent.PHONE_VERIFICATION);
        verifyReq.setIpAddress(metadata.getIpAddress());
        verifyReq.setUserAgent(metadata.getUserAgent());
        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
        verifyReq.setMaxAttempts(maxAttempts);
        verifyReq.setExpiryMinutes(expiryMinutes);
        verifyReq.setOtpLength(otpLength);

        return verificationService.initiateVerification(verifyReq);
    }

    /**
     * Completes email verification and updates user entity.
     */
    @Transactional
    public VerifyCodeRes completeEmailVerification(@Valid VerifyIdentityReq req) {
        VerifyCodeReq verifyReq = new VerifyCodeReq();
        verifyReq.setFacilityId(req.getFacilityId());
        verifyReq.setVerificationId(req.getVerificationId());
        verifyReq.setCode(req.getCode());
        verifyReq.setMaxAttempts(req.getMaxAttempts());

        VerifyCodeRes res = verificationService.verify(verifyReq);

        if (res.getSuccess()) {
            updateEmailVerified(req.getUserType(), req.getUserId());
        }

        return res;
    }

    /**
     * Completes phone verification and updates user entity.
     */
    @Transactional
    public VerifyCodeRes completePhoneVerification(@Valid VerifyIdentityReq req) {
        VerifyCodeReq verifyReq = new VerifyCodeReq();
        verifyReq.setFacilityId(req.getFacilityId());
        verifyReq.setVerificationId(req.getVerificationId());
        verifyReq.setCode(req.getCode());
        verifyReq.setMaxAttempts(req.getMaxAttempts());

        VerifyCodeRes res = verificationService.verify(verifyReq);

        if (res.getSuccess()) {
            updatePhoneVerified(req.getUserType(), req.getUserId());
        }

        return res;
    }

    /**
     * Gets the onboarding status for a user.
     */
    @Transactional(readOnly = true)
    public OnboardingStatusRes getOnboardingStatus(UserType userType, Long userId, Long facilityId) {
        OnboardingStatusRes status = new OnboardingStatusRes();

        if (userType.isStaff()) {
            StaffEntity staff = staffRepo.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + userId));

            // Email verification
            status.setEmailVerificationEnabled(authConfigHelper.getEmailVerificationEnabled(facilityId));
            status.setEmailVerificationRequired(authConfigHelper.getEmailVerificationRequired(facilityId));
            status.setEmailVerified(Boolean.TRUE.equals(staff.getIsEmailVerified()));
            status.setEmailVerifiedAt(staff.getEmailVerifiedAt());

            // Phone verification
            status.setPhoneVerificationEnabled(authConfigHelper.getPhoneVerificationEnabled(facilityId));
            status.setPhoneVerificationRequired(authConfigHelper.getPhoneVerificationRequired(facilityId));
            status.setPhoneVerified(Boolean.TRUE.equals(staff.getIsPhoneVerified()));
            status.setPhoneVerifiedAt(staff.getPhoneVerifiedAt());

            // Profile picture
            status.setProfilePictureEnabled(authConfigHelper.getStaffProfilePictureEnabled(facilityId));
            status.setProfilePictureRequired(authConfigHelper.getStaffProfilePictureRequired(facilityId));
            status.setProfilePictureSet(staff.getProfilePictureUrl() != null && !staff.getProfilePictureUrl().isBlank());

            // Doctor profile
            if (isDoctorRole(userId)) {
                status.setDoctorProfileEnabled(authConfigHelper.getDoctorProfileEnabled(facilityId));
                status.setDoctorProfileRequired(authConfigHelper.getDoctorProfileRequired(facilityId));
                status.setDoctorProfileComplete(isDoctorProfileComplete(userId));
            }

        } else if (userType.isPatient()) {
            PatientEntity patient = patientRepo.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + userId));

            // Email verification
            status.setEmailVerificationEnabled(authConfigHelper.getEmailVerificationEnabled(facilityId));
            status.setEmailVerificationRequired(authConfigHelper.getEmailVerificationRequired(facilityId));
            status.setEmailVerified(Boolean.TRUE.equals(patient.getIsEmailVerified()));
            status.setEmailVerifiedAt(patient.getEmailVerifiedAt());

            // Phone verification
            status.setPhoneVerificationEnabled(authConfigHelper.getPhoneVerificationEnabled(facilityId));
            status.setPhoneVerificationRequired(authConfigHelper.getPhoneVerificationRequired(facilityId));
            status.setPhoneVerified(Boolean.TRUE.equals(patient.getIsPhoneVerified()));
            status.setPhoneVerifiedAt(patient.getPhoneVerifiedAt());

            // Profile picture
            status.setProfilePictureEnabled(authConfigHelper.getPatientProfilePictureEnabled(facilityId));
            status.setProfilePictureRequired(authConfigHelper.getPatientProfilePictureRequired(facilityId));
            status.setProfilePictureSet(patient.getProfilePictureUrl() != null && !patient.getProfilePictureUrl().isBlank());
        }

        return status;
    }

    // =========================================================================
    // Private Helper Methods
    // =========================================================================

    private String getUserEmail(UserType userType, Long userId) {
        if (userType.isStaff()) {
            return staffRepo.findById(userId).map(StaffEntity::getEmail).orElse(null);
        } else if (userType.isPatient()) {
            return patientRepo.findById(userId).map(PatientEntity::getEmail).orElse(null);
        }
        throw new IllegalArgumentException("Invalid user type: " + userType);
    }

    private String getUserPhone(UserType userType, Long userId) {
        if (userType.isStaff()) {
            return staffRepo.findById(userId).map(StaffEntity::getPhone).orElse(null);
        } else if (userType.isPatient()) {
            return patientRepo.findById(userId).map(PatientEntity::getPhone).orElse(null);
        }
        throw new IllegalArgumentException("Invalid user type: " + userType);
    }

    private void updateEmailVerified(UserType userType, Long userId) {
        LocalDateTime now = LocalDateTime.now();
        if (userType.isStaff()) {
            StaffEntity staff = staffRepo.findById(userId).orElseThrow();
            staff.setIsEmailVerified(true);
            staff.setEmailVerifiedAt(now);
            staffRepo.save(staff);
            log.info("Email verified for staff: {}", userId);
        } else if (userType.isPatient()) {
            PatientEntity patient = patientRepo.findById(userId).orElseThrow();
            patient.setIsEmailVerified(true);
            patient.setEmailVerifiedAt(now);
            patientRepo.save(patient);
            log.info("Email verified for patient: {}", userId);
        }
    }

    private void updatePhoneVerified(UserType userType, Long userId) {
        LocalDateTime now = LocalDateTime.now();
        if (userType.isStaff()) {
            StaffEntity staff = staffRepo.findById(userId).orElseThrow();
            staff.setIsPhoneVerified(true);
            staff.setPhoneVerifiedAt(now);
            staffRepo.save(staff);
            log.info("Phone verified for staff: {}", userId);
        } else if (userType.isPatient()) {
            PatientEntity patient = patientRepo.findById(userId).orElseThrow();
            patient.setIsPhoneVerified(true);
            patient.setPhoneVerifiedAt(now);
            patientRepo.save(patient);
            log.info("Phone verified for patient: {}", userId);
        }
    }

    private boolean isDoctorRole(Long staffId) {
        return doctorRepo.existsById(staffId);
    }

    private boolean isDoctorProfileComplete(Long staffId) {
        return doctorRepo.findById(staffId)
                .map(d -> d.getSpeciality() != null && d.getQualification() != null && d.getRegistrationNo() != null)
                .orElse(false);
    }
}
