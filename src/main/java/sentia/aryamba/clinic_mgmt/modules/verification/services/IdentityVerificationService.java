package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.PatientOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.StaffOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.UserOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.identityverification.models.ContactVerificationStatus;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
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

//    private final VerificationService verificationService;
//    private final StaffRepo staffRepo;
//    private final PatientRepo patientRepo;
//    private final DoctorRepo doctorRepo;
//    private final IdentityAccessConfigHelper identityAccessConfigHelper;
//    private final StaffHelperService staffHelperService;
//    private final PatientHelperService patientHelperService;
//    private final RoleRepo roleRepo;
//
//    /**
//     * Gets the onboarding status for a user.
//     */
//    @Transactional(readOnly = true)
//    public UserOnboardingStatus getOnboardingStatus(@NotNull UserType userType, @NotNull Long facilityId, @NotNull Long userId) {
//
//
//        UserOnboardingStatus status;
//
//        // Build Contact Verification Status
//        ContactVerificationStatus contactStatus = new ContactVerificationStatus();
//        if (userType.isStaff()) {
//            var staffEither = staffHelperService.findActiveSelfEither(facilityId, userId);
//            if (staffEither.isError()) {
//                throw new DataInConsistentException("Staff not found or inactive for ID: " + userId);
//            }
//
//            StaffOnboardingStatus staffStatus = new StaffOnboardingStatus();
//            status = staffStatus;
//            status.setUserType(UserType.STAFF);
//
//            // Email verification
//            contactStatus.setEmailVerificationEnabled(identityAccessConfigHelper.getStaffOnboardingEmailVerificationEnabled(facilityId));
//            contactStatus.setEmailVerificationRequired(identityAccessConfigHelper.getStaffOnboardingEmailVerificationRequired(facilityId));
//            contactStatus.setEmailVerified(Boolean.TRUE.equals(staffEither.getValue().getIsEmailVerified()));
//            contactStatus.setEmailVerifiedAt(staffEither.getValue().getEmailVerifiedAt());
//
//            // Profile picture logic removed
//
//
//            // Doctor profile
//            if (isDoctorRole(userId)) {
//                staffStatus.setDoctorProfileEnabled(identityAccessConfigHelper.getDoctorProfileEnabled(facilityId));
//                staffStatus.setDoctorProfileRequired(identityAccessConfigHelper.getDoctorProfileRequired(facilityId));
//                staffStatus.setDoctorProfileComplete(isDoctorProfileComplete(userId));
//            } else {
//                staffStatus.setDoctorProfileEnabled(false);
//                staffStatus.setDoctorProfileRequired(false);
//                staffStatus.setDoctorProfileComplete(false);
//            }
//
//        } else if (userType.isPatient()) {
//            var patientEither = patientHelperService.findActiveEither(facilityId, userId);
//
//            PatientOnboardingStatus patientStatus = new PatientOnboardingStatus();
//            status = patientStatus;
//            status.setUserType(UserType.PATIENT);
//
//            // Email verification
//            contactStatus.setEmailVerificationEnabled(identityAccessConfigHelper.getEmailVerificationEnabled(facilityId));
//            contactStatus.setEmailVerificationRequired(identityAccessConfigHelper.getEmailVerificationRequired(facilityId));
//            contactStatus.setEmailVerified(Boolean.TRUE.equals(patient.getIsEmailVerified()));
//            contactStatus.setEmailVerifiedAt(patient.getEmailVerifiedAt());
//
//            // Phone verification
//            contactStatus.setPhoneVerificationEnabled(identityAccessConfigHelper.getPhoneVerificationEnabled(facilityId));
//            contactStatus.setPhoneVerificationRequired(identityAccessConfigHelper.getPhoneVerificationRequired(facilityId));
//            contactStatus.setPhoneVerified(Boolean.TRUE.equals(patient.getIsPhoneVerified()));
//            contactStatus.setPhoneVerifiedAt(patient.getPhoneVerifiedAt());
//
//            // Profile picture logic removed
//
//        } else {
//            throw new IllegalArgumentException("Invalid user type: " + userType);
//        }
//
//        status.setContactVerificationStatus(contactStatus);
//        return status;
//    }
//
//
//    public ResEither<HttpError, UserOnboardingStatus> doGetUserOnboardingStatus(@NotNull UserType userType, @NotNull Long facilityId, @NotNull Long userId) {
//        if (userType.isStaff()) {
//            // Find Active Staff
//            var staffEither = staffHelperService.findActiveSelfEither(facilityId, userId);
//            if (staffEither.isError()) {
//                return ResEither.error(staffEither.getError());
//            }
//            StaffEntity staffEntity = staffEither.getValue();
//
//            // Build Contact Verification Status
//            var contactVerificationStatus = new ContactVerificationStatus();
//
//            // Email Verification
//            contactVerificationStatus.setEmailVerificationEnabled(identityAccessConfigHelper.getStaffOnboardingEmailVerificationEnabled(facilityId));
//            contactVerificationStatus.setEmailVerificationRequired(identityAccessConfigHelper.getStaffOnboardingEmailVerificationRequired(facilityId));
//            contactVerificationStatus.setEmailVerified(Boolean.TRUE.equals(staffEntity.getIsEmailVerified()));
//
//            // Phone Verification
//            contactVerificationStatus.setPhoneVerificationEnabled(identityAccessConfigHelper.getStaffOnboardingPhoneVerificationEnabled(facilityId));
//            contactVerificationStatus.setPhoneVerificationRequired(identityAccessConfigHelper.getStaffOnboardingPhoneVerificationRequired(facilityId));
//            contactVerificationStatus.setPhoneVerified(Boolean.TRUE.equals(staffEntity.getIsPhoneVerified()));
//
//            // Build Staff Onboarding Status
//            var staffStatus = new StaffOnboardingStatus();
//            staffStatus.setUserType(UserType.STAFF);
//            staffStatus.setContactVerificationStatus(contactVerificationStatus);
//
//            // Doctor Profile
//            RoleType roleType = roleRepo.findRoleTypeByRoleId(userId).orElseThrow(() -> new DataInConsistentException("Role not found for staff ID: " + userId));
//            if (roleType.isDoctor()) {
//                staffStatus.setDoctorProfileEnabled(identityAccessConfigHelper.getStaffOnboardingDoctorProfileEnabled(facilityId));
//            }
//
//        } else {
//
//        }
//    }
//
//
//    /**
//     * Initiates email verification for a user.
//     */
//    @Transactional
//    public InitiateVerificationRes initiateEmailVerification(@Valid RequestMetadata metadata, @Valid InitiateEmailVerificationReq req) {
//
//        Long facilityId = req.getFacilityId();
//        String email = getUserEmail(req.getUserType(), req.getUserId());
//
//        if (email == null || email.isBlank()) {
//            throw new IllegalStateException("User does not have an email address configured.");
//        }
//
//        // Get configuration
//        int rateLimitWindow = identityAccessConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
//        int maxAttempts = identityAccessConfigHelper.getVerificationMaxAttempts(facilityId);
//        int expiryMinutes = identityAccessConfigHelper.getVerificationExpiryMinutes(facilityId);
//        int otpLength = identityAccessConfigHelper.getVerificationOtpLength(facilityId);
//
//        // Build verification request
//        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
//        verifyReq.setFacilityId(facilityId);
//        verifyReq.setEmail(email);
//        verifyReq.setPhone(null);
//        verifyReq.setPhoneOtpChannel(PhoneOtpChannel.EMAIL);
//        verifyReq.setVerificationIntent(VerificationIntent.EMAIL_VERIFICATION);
//        verifyReq.setIpAddress(metadata.getIpAddress());
//        verifyReq.setUserAgent(metadata.getUserAgent());
//        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
//        verifyReq.setMaxAttempts(maxAttempts);
//        verifyReq.setExpiryMinutes(expiryMinutes);
//        verifyReq.setOtpLength(otpLength);
//
//        return verificationService.initiateVerification(verifyReq);
//    }
//
//    /**
//     * Initiates phone verification for a user.
//     */
//    @Transactional
//    public InitiateVerificationRes initiatePhoneVerification(@Valid RequestMetadata metadata, @Valid InitiatePhoneVerificationReq req) {
//
//        Long facilityId = req.getFacilityId();
//        String phone = getUserPhone(req.getUserType(), req.getUserId());
//
//        if (phone == null || phone.isBlank()) {
//            throw new IllegalStateException("User does not have a phone number configured.");
//        }
//
//        // Get configuration
//        int rateLimitWindow = identityAccessConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
//        int maxAttempts = identityAccessConfigHelper.getVerificationMaxAttempts(facilityId);
//        int expiryMinutes = identityAccessConfigHelper.getVerificationExpiryMinutes(facilityId);
//        int otpLength = identityAccessConfigHelper.getVerificationOtpLength(facilityId);
//
//        // Build verification request
//        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
//        verifyReq.setFacilityId(facilityId);
//        verifyReq.setEmail(null);
//        verifyReq.setPhone(phone);
//        verifyReq.setPhoneOtpChannel(req.getChannel());
//        verifyReq.setVerificationIntent(VerificationIntent.PHONE_VERIFICATION);
//        verifyReq.setIpAddress(metadata.getIpAddress());
//        verifyReq.setUserAgent(metadata.getUserAgent());
//        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
//        verifyReq.setMaxAttempts(maxAttempts);
//        verifyReq.setExpiryMinutes(expiryMinutes);
//        verifyReq.setOtpLength(otpLength);
//
//        return verificationService.initiateVerification(verifyReq);
//    }
//
//    /**
//     * Completes email verification and updates user entity.
//     */
//    @Transactional
//    public VerifyCodeRes completeEmailVerification(@Valid VerifyIdentityReq req) {
//        VerifyCodeReq verifyReq = new VerifyCodeReq();
//        verifyReq.setFacilityId(req.getFacilityId());
//        verifyReq.setVerificationId(req.getVerificationId());
//        verifyReq.setCode(req.getCode());
//        verifyReq.setMaxAttempts(req.getMaxAttempts());
//
//        VerifyCodeRes res = verificationService.verify(verifyReq);
//
//        if (res.getSuccess()) {
//            updateEmailVerified(req.getUserType(), req.getUserId());
//        }
//
//        return res;
//    }
//
//    /**
//     * Completes phone verification and updates user entity.
//     */
//    @Transactional
//    public VerifyCodeRes completePhoneVerification(@Valid VerifyIdentityReq req) {
//        VerifyCodeReq verifyReq = new VerifyCodeReq();
//        verifyReq.setFacilityId(req.getFacilityId());
//        verifyReq.setVerificationId(req.getVerificationId());
//        verifyReq.setCode(req.getCode());
//        verifyReq.setMaxAttempts(req.getMaxAttempts());
//
//        VerifyCodeRes res = verificationService.verify(verifyReq);
//
//        if (res.getSuccess()) {
//            updatePhoneVerified(req.getUserType(), req.getUserId());
//        }
//
//        return res;
//    }
//
//
//    // =========================================================================
//    // Private Helper Methods
//    // =========================================================================
//
//    private String getUserEmail(UserType userType, Long userId) {
//        if (userType.isStaff()) {
//            return staffRepo.findById(userId).map(StaffEntity::getEmail).orElse(null);
//        } else if (userType.isPatient()) {
//            return patientRepo.findById(userId).map(PatientEntity::getEmail).orElse(null);
//        }
//        throw new IllegalArgumentException("Invalid user type: " + userType);
//    }
//
//    private String getUserPhone(UserType userType, Long userId) {
//        if (userType.isStaff()) {
//            return staffRepo.findById(userId).map(StaffEntity::getPhone).orElse(null);
//        } else if (userType.isPatient()) {
//            return patientRepo.findById(userId).map(PatientEntity::getPhone).orElse(null);
//        }
//        throw new IllegalArgumentException("Invalid user type: " + userType);
//    }
//
//    private void updateEmailVerified(UserType userType, Long userId) {
//        LocalDateTime now = LocalDateTime.now();
//        if (userType.isStaff()) {
//            StaffEntity staff = staffRepo.findById(userId).orElseThrow();
//            staff.setIsEmailVerified(true);
//            staff.setEmailVerifiedAt(now);
//            staffRepo.save(staff);
//            log.info("Email verified for staff: {}", userId);
//        } else if (userType.isPatient()) {
//            PatientEntity patient = patientRepo.findById(userId).orElseThrow();
//            patient.setIsEmailVerified(true);
//            patient.setEmailVerifiedAt(now);
//            patientRepo.save(patient);
//            log.info("Email verified for patient: {}", userId);
//        }
//    }
//
//    private void updatePhoneVerified(UserType userType, Long userId) {
//        LocalDateTime now = LocalDateTime.now();
//        if (userType.isStaff()) {
//            StaffEntity staff = staffRepo.findById(userId).orElseThrow();
//            staff.setIsPhoneVerified(true);
//            staff.setPhoneVerifiedAt(now);
//            staffRepo.save(staff);
//            log.info("Phone verified for staff: {}", userId);
//        } else if (userType.isPatient()) {
//            PatientEntity patient = patientRepo.findById(userId).orElseThrow();
//            patient.setIsPhoneVerified(true);
//            patient.setPhoneVerifiedAt(now);
//            patientRepo.save(patient);
//            log.info("Phone verified for patient: {}", userId);
//        }
//    }
//
//    private boolean isDoctorRole(Long staffId) {
//        return doctorRepo.existsById(staffId);
//    }
//
//    private boolean isDoctorProfileComplete(Long staffId) {
//        return doctorRepo.findById(staffId).map(d -> d.getSpeciality() != null && d.getQualification() != null && d.getRegistrationNo() != null).orElse(false);
//    }
}
