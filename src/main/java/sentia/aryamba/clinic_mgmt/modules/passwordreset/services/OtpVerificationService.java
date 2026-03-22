package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.VerificationEntityPrerequisite;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.models.ForgotPasswordEmailDto;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.services.ForgotPasswordNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ForgetPasswordMessageData;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ResendOTPRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.VerifyOTPRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationHelper;

import java.util.List;

/**
 * Service for handling OTP verification and password reset notifications.
 * Code Review: COMPLETED
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OtpVerificationService {
    private final VerificationHelper verificationHelper;
    private final OtpGenerator otpGenerator;
    private final NotificationMessageHandler notificationMessageHandler;
    private final IDAConfigHelper idaConfigHelper;
    private final NotificationSender notificationSender;
    private final ForgotPasswordNotificationDtoMapper notificationDtoMapper;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    public void verifyOTP(VerifyOTPRequest request) {
        String otpSessionId = request.getOtpSessionId();
        VerificationEntity verificationEntity = verificationHelper.fetchEntityByActionId(otpSessionId);
        OtpEntity otpEntity = verificationHelper.fetchOtpDataByVerificationId(verificationEntity.getVerificationId());
        boolean expired = otpEntity.isExpired();
        if (expired) {
            throw new OTPExpiredException();
        }
        boolean isOTPMatching = otpGenerator.verifyOtp(request.getOtp(), otpEntity.getOtp());
        if (isOTPMatching) {
            verificationHelper.updateStatus(verificationEntity,otpEntity);
        } else {
            throw new OTPInvalidException();
        }
    }

    public void resendOTP(ResendOTPRequest request,@Nullable Long facilityId){
        if(facilityId == null){
            facilityId = 0L;
        }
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
            boolean isSuccess = sendOtpToRecipient(prerequisite, "ForgetPwd");
            if (isSuccess) {
                verificationHelper.updateOtpForResend(verificationEntity, prerequisite, otpEntity);
                log.info("Resent the Notification {}", verificationEntity.getActionId());
            }
        } else {
            throw new OTPAttemptExceedException();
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

    public Boolean sendOtpToRecipient(VerificationEntityPrerequisite prerequisite, String useCase) {
        try {
            ForgetPasswordMessageData messageData = new ForgetPasswordMessageData();
            messageData.setOtp(prerequisite.getOtp());
            messageData.setUserIdentifier(prerequisite.getRecipient());
            boolean isSuccess = true;
            if (prerequisite.getChannelType()==ChannelType.sms) {
                int expiryInMinute = idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);

                // todo usecase - 2FA auth - handle all usecases
                NotificationUseCase notificationUseCase =
                        useCase.equalsIgnoreCase("MobileVerification")
                                ? NotificationUseCase.MobileNumberVerification
                                : NotificationUseCase.ForgotPassword;
                isSuccess = notificationMessageHandler.triggerNotification(
                        messageData,
                        notificationUseCase,
                        prerequisite.getRecipient(),
                        null,
                        List.of(ChannelType.sms)
                );
            } else if (prerequisite.getChannelType()==ChannelType.whatsapp) {
                int expiryInMinute = idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);
                isSuccess = notificationMessageHandler.triggerNotification(messageData,
                                                                           NotificationUseCase.MobileNumberVerification,
                                                                           null,
                                                                           prerequisite.getRecipient(),
                                                                           List.of(ChannelType.whatsapp));
            } else if (prerequisite.getChannelType()==ChannelType.email) {
                Long facilityId = null;
                int expiryInMinute = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);

                // Fetch staff or patient entity for full name
                //TODO: The facility id provided here is a workaround from the caller of this method. To get the
                // actual templates, facility id was retrieved from the user again
                StaffEntity staff = null;
                PatientEntity patient = null;
                if (prerequisite.getStaffId() != null) {
                    staff = staffRepo.findByStaffId(prerequisite.getStaffId()).orElse(null);
                    if(staff != null) {
                        facilityId = staff.getFacilityId();
                    }
                } else if (prerequisite.getPatientId() != null) {
                    patient = patientRepo.findByPatientId(prerequisite.getPatientId()).orElse(null);
                    if(patient != null) {
                        facilityId = patient.getFacilityId();
                    }
                }

                // Build email DTO using mapper
                ForgotPasswordEmailDto emailDto = notificationDtoMapper.buildEmailDto(
                        prerequisite.getOtp(),
                        expiryInMinute,
                        facilityId,
                        staff,
                        patient
                );

                // Create notification recipient
                NotificationRecipient recipient = new NotificationRecipient();
                recipient.setEmail(prerequisite.getRecipient());

                // Send email notification
                notificationSender.sendNotificationAsync(
                    MessageTemplateKeys.FORGOT_PASSWORD_EMAIL_OTP,
                    recipient,
                    emailDto
                );
            }
            if (!isSuccess) {
                throw new Exception("Failed to Send OTP");
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to Send OTP to recipient {} {}", prerequisite.getRecipient(), e.getMessage());
            throw new OTPFailedException();
        }
    }
}