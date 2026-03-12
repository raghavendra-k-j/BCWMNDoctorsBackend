package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.VerificationEntityPrerequisite;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ForgetPasswordMessageData;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ResendOTPRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.VerifyOTPRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationHelper;

import java.util.List;

@Slf4j
@Service
public class OtpVerificationService {
    private final VerificationHelper verificationHelper;
    private final OtpGenerator otpGenerator;
    private final NotificationMessageHandler notificationMessageHandler;
    private final IDAConfigHelper idaConfigHelper;

    public OtpVerificationService(VerificationHelper verificationHelper, OtpGenerator otpGenerator, NotificationMessageHandler notificationMessageHandler,
                                  IDAConfigHelper idaConfigHelper) {
        this.verificationHelper = verificationHelper;
        this.otpGenerator = otpGenerator;
        this.notificationMessageHandler = notificationMessageHandler;
        this.idaConfigHelper = idaConfigHelper;
    }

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
                int expiryInMinute = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(prerequisite.getFacilityId());
                messageData.setOtpValidityMinutes(expiryInMinute);
                //todo Email Notification to be implemented
            }
            if (!isSuccess) {
                throw new Exception("Failed to Send OTP");
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to Send OTP to recipient {}",
                      prerequisite.getRecipient());
            throw new OTPFailedException();
        }
    }
}
