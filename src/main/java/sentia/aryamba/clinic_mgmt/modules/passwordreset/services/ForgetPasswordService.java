package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.VerificationEntityPrerequisite;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationHelper;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
public class ForgetPasswordService {
    private final Long facilityId = 0L;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final OtpGenerator otpGenerator;
    private final VerificationHelper verificationHelper;
    private final PasswordService passwordService;
    private final NotificationMessageHandler notificationMessageHandler;
    private final IDAConfigHelper idaConfigHelper;

    public ForgetPasswordService(StaffRepo staffRepo, PatientRepo patientRepo, OtpGenerator otpGenerator, VerificationHelper verificationHelper, PasswordService passwordService,
                                 NotificationMessageHandler notificationMessageHandler, IDAConfigHelper idaConfigHelper) {
        this.staffRepo = staffRepo;
        this.patientRepo = patientRepo;
        this.otpGenerator = otpGenerator;
        this.verificationHelper = verificationHelper;
        this.passwordService = passwordService;
        this.notificationMessageHandler = notificationMessageHandler;
        this.idaConfigHelper = idaConfigHelper;
    }

    public ForgetPasswordResponse initiateForgetPassword(RequestMetadata requestMetadata, @Valid ForgetPasswordRequest request) {
        ChannelType channelType = request.getChannelType();
        String recipient = request.getRecipient();
        UserType userType = request.getUserType();
        log.debug("Initiating Forget Password with {} {} {}", recipient, userType.getValue(), channelType);
        if (userType.isStaff()) {
            Optional<StaffEntity> optionalStaffEntity = staffRepo.findFirstByEmailOrPhone(recipient, recipient);
            if (optionalStaffEntity.isPresent()) {
                Long staffId = optionalStaffEntity.get().getStaffId();
                String otp = otpGenerator.generateOtp();
                System.out.println("Generated OTP is" + otp);
                VerificationEntityPrerequisite prerequisite = new VerificationEntityPrerequisite();
                prerequisite.setOtp(otp);
                prerequisite.setRecipient(recipient);
                prerequisite.setChannelType(channelType);
                prerequisite.setUserType(userType);
                prerequisite.setStaffId(staffId);
                prerequisite.setFacilityId(facilityId);
                prerequisite.setMetadata(requestMetadata);
                Boolean isSuccess = sendOtpToRecipient(prerequisite);
                if (isSuccess) {
                    log.info("OTP is sent to Staff {}", recipient);
                    String otpSessionId = writeNewRowInVerification(prerequisite);
                    return new ForgetPasswordResponse(otpSessionId);
                } else {
                    System.out.println("OTP failed to send " + recipient);
                }
            } else {
                log.error("Staff not found with recipient : {}", recipient);
                throw new UserNotFoundException();
            }
        } else if (userType.isPatient()) {
            Optional<PatientEntity> optionalPatientEntity = patientRepo.findFirstByEmailOrPhone(recipient, recipient);
            if (optionalPatientEntity.isPresent()) {
                String patientId = optionalPatientEntity.get().getPatientId();
                String otp = otpGenerator.generateOtp();
                System.out.println("Generated OTP is" + otp);
                VerificationEntityPrerequisite prerequisite = new VerificationEntityPrerequisite();
                prerequisite.setOtp(otp);
                prerequisite.setRecipient(recipient);
                prerequisite.setChannelType(channelType);
                prerequisite.setUserType(userType);
                prerequisite.setPatientId(patientId);
                prerequisite.setFacilityId(facilityId);
                prerequisite.setMetadata(requestMetadata);
                Boolean isSuccess = sendOtpToRecipient(prerequisite);
                if (isSuccess) {
                    log.info("OTP is sent to Patient {}", recipient);
                    String otpSessionId = writeNewRowInVerification(prerequisite);
                    return new ForgetPasswordResponse(otpSessionId);
                } else {
                    System.out.println("OTP failed to send " + recipient);
                }
            } else {
                log.error("Patient not found with recipient : {}", recipient);
                throw new UserNotFoundException();
            }
        } else {
            throw new UserTypeInvalidException();
        }
        return null;
    }

    @Transactional
    private String writeNewRowInVerification(VerificationEntityPrerequisite prerequisite) {
        VerificationEntity savedEntity = verificationHelper.createEntityWithoutActor(prerequisite);
        verificationHelper.createAndSaveOtp(savedEntity, prerequisite);
        String otpSessionId = savedEntity.getActionId();
        if (otpSessionId!=null) {
            log.info("OTP session Id is create for {}", prerequisite.getRecipient());
            return otpSessionId;
        } else {
            log.error("Otp Session Id is not Created for {}", prerequisite.getRecipient());
            throw new ForgetPasswordInitiateException();
        }
    }

    private Boolean sendOtpToRecipient(VerificationEntityPrerequisite prerequisite) {
        try {
            ForgetPasswordMessageData messageData = new ForgetPasswordMessageData();
            messageData.setOtp(prerequisite.getOtp());
            messageData.setUserIdentifier(prerequisite.getRecipient());
            boolean isSuccess = false;
            if (prerequisite.getChannelType()==ChannelType.sms) {
                int expiryInMinute = idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);
                isSuccess = notificationMessageHandler.triggerNotification(messageData, NotificationUseCase.ForgotPassword, prerequisite.getRecipient(), null);
            } else if (prerequisite.getChannelType()==ChannelType.whatsapp) {
                int expiryInMinute = idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);
                isSuccess = notificationMessageHandler.triggerNotification(messageData, NotificationUseCase.ForgotPassword, null, prerequisite.getRecipient());
            } else if (prerequisite.getChannelType()==ChannelType.email) {
                int expiryInMinute = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);
                //todo Email Notification to be implemented
            }
            if (!isSuccess) {
                throw new Exception("Failed to Send OTP");
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to Send OTP to recipient {}", prerequisite.getRecipient());
            throw new OTPFailedException();
        }
    }

    @Transactional
    public void verifyOTP(VerifyForgetPasswordRequest request) {
        String otpSessionId = request.getOtpSessionId();
        VerificationEntity verificationEntity = verificationHelper.fetchEntityByActionId(otpSessionId);
        OtpEntity otpEntity = verificationHelper.fetchOtpDataByVerificationId(verificationEntity.getVerificationId());
        boolean expired = otpEntity.isExpired();
        if (expired) {
            throw new OTPExpiredException();
        }
        boolean isOTPMatching = otpGenerator.verifyOtp(request.getOtp(), otpEntity.getOtp());
        if (isOTPMatching) {
            verificationHelper.updateStatus(verificationEntity);
        } else {
            throw new OTPInvalidException();
        }
    }

    @Transactional
    public void setPassword(@Valid ForgotPasswordSetPasswordRequest request) {
        String otpSessionId = request.getOtpSessionId();
        VerificationEntity verificationEntity = verificationHelper.fetchEntityByActionId(otpSessionId);
        OtpEntity otpEntity = verificationHelper.fetchOtpDataByVerificationId(verificationEntity.getVerificationId());
        UserType userType = getUserTypeFromEntity(verificationEntity);
        if (verificationEntity.getStatus()!=VerificationStatus.VERIFIED) {
            throw new OTPNotVerifiedException();
        }
        LocalDateTime expiresAt = otpEntity.getOtpExpiresAt();
        LocalDateTime now = LocalDateTime.now();
        boolean expired = now.isAfter(expiresAt);
        if (expired) {
            throw new OTPExpiredException();
        }
        if (userType.isStaff()) {
            Optional<StaffEntity> optionalStaffEntity = staffRepo.findByStaffId(verificationEntity.getStaffId());
            if (optionalStaffEntity.isEmpty()) {
                log.error("Staff Entity is not found for Id {}", verificationEntity.getStaffId());
                throw new UserNotFoundException();
            }
            StaffEntity staff = optionalStaffEntity.get();
            String encodedPassword = passwordService.encode(request.getPassword());
            staff.setPasswordHash(encodedPassword);
            staffRepo.save(staff);
        } else if (userType.isPatient()) {
            Optional<PatientEntity> optionalPatientEntity = patientRepo.findByPatientId(verificationEntity.getPatientId());
            if (optionalPatientEntity.isEmpty()) {
                log.error("Patient Entity is not found for Id{}", verificationEntity.getPatientId());
                throw new UserNotFoundException();
            }
            PatientEntity patientEntity = optionalPatientEntity.get();
            String encodedPassword = passwordService.encode(request.getPassword());
            patientEntity.setPasswordHash(encodedPassword);
            patientRepo.save(patientEntity);
        }
    }

    @Transactional
    public void resendOTP(@Valid ForgotPasswordResendOTPRequest request) {
        String otpSessionId = request.getOtpSessionId();
        VerificationEntity verificationEntity = verificationHelper.fetchEntityByActionId(otpSessionId);
        OtpEntity otpEntity = verificationHelper.fetchOtpDataByVerificationId(verificationEntity.getVerificationId());
        Integer attempt = otpEntity.getAttempts();
        boolean expired = otpEntity.isExpired();
        if (expired) {
            throw new OTPExpiredException();
        }
        attempt = attempt + 1;
        int maxAttemptForOTP = 3;
        if (attempt <= maxAttemptForOTP) {
            otpEntity.setAttempts(attempt);
            ChannelType channelType = getChannelTypeFromEntity(verificationEntity);
            String recipient = getRecipientFromEntity(verificationEntity);
            String otp = otpGenerator.generateOtp();
            System.out.println("Generated OTP is " + otp);
            VerificationEntityPrerequisite prerequisite = new VerificationEntityPrerequisite();
            prerequisite.setOtp(otp);
            prerequisite.setRecipient(recipient);
            prerequisite.setChannelType(channelType);
            prerequisite.setFacilityId(facilityId);
            boolean isSuccess = sendOtpToRecipient(prerequisite);
            if (isSuccess) {
                verificationHelper.updateOtpForResend(verificationEntity, prerequisite, otpEntity);
                log.info("Resent the Notification {}", verificationEntity.getActionId());
            }
        } else {
            throw new OTPAttemptExceedException();
        }
    }

    private UserType getUserTypeFromEntity(VerificationEntity verificationEntity) {
        if (verificationEntity.getStaffId()!=null) {
            return UserType.STAFF;
        } else if (verificationEntity.getPatientId()!=null) {
            return UserType.PATIENT;
        } else {
            log.error("UserType now found for the otpSessionId {}", verificationEntity.getActionId());
            throw new UserTypeInvalidException();
        }
    }

    private ChannelType getChannelTypeFromEntity(VerificationEntity verificationEntity) {
        if (verificationEntity.getEmail()!=null) {
            return ChannelType.email;
        } else if (verificationEntity.getPhone()!=null) {
            if (verificationEntity.getPhoneOtpChannel()==PhoneOtpChannel.SMS) {
                return ChannelType.sms;
            } else if (verificationEntity.getPhoneOtpChannel()==PhoneOtpChannel.WHATSAPP) {
                return ChannelType.whatsapp;
            } else {
                throw new ChannelTypeNotFoundException();
            }
        } else {
            throw new ChannelTypeNotFoundException();
        }
    }

    private String getRecipientFromEntity(VerificationEntity entity) {
        ChannelType channelType = getChannelTypeFromEntity(entity);
        if (channelType==ChannelType.email) {
            return entity.getEmail();
        } else {
            return entity.getPhone();
        }
    }
}

