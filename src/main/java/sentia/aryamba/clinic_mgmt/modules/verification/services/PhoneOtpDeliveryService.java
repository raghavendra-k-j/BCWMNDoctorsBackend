package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.AsyncConfig;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationMessageData;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;

/**
 * Async OTP delivery via SMS or WhatsApp.
 * <p>
 * Runs in a separate thread pool to avoid blocking the main transaction.
 * Extends AbstractOtpDeliveryService to handle delivery status tracking.
 */
@Slf4j
@Service
public class PhoneOtpDeliveryService extends AbstractOtpDeliveryService {

    private final IDAConfigHelper idaConfigHelper;
    private final NotificationMessageHandler notificationMessageHandler;

    public PhoneOtpDeliveryService(
            AppMessageSource ms,
            OtpRepo otpRepo,
            FacilityRepo facilityRepo,
            IDAConfigHelper idaConfigHelper, NotificationMessageHandler notificationMessageHandler
    ) {
        super(otpRepo, facilityRepo, ms);
        this.idaConfigHelper = idaConfigHelper;
        this.notificationMessageHandler = notificationMessageHandler;
    }

    /**
     * Sends OTP via SMS or WhatsApp asynchronously.
     * Updates delivery status to DELIVERED on success, FAILED on error.
     */
    @Async(AsyncConfig.VERIFICATION_PHONE_EXECUTOR)
    public void sendOtpAsync(Long otpId, String phone, String otpCode, PhoneOtpChannel channel, Long facilityId) {
        processDelivery(otpId, "Phone delivery (" + channel + ")", () -> {
            String facilityName = getFacilityName(facilityId);
            int expiryMinutes = idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(facilityId);
            String message = buildOtpMessage(otpCode, facilityName, expiryMinutes);

            VerificationMessageData verificationEntity = new VerificationMessageData();
            verificationEntity.setPhone(phone);
            verificationEntity.setOtp(otpCode);
            verificationEntity.setDuration(expiryMinutes);

            notificationMessageHandler.triggerNotification(verificationEntity, NotificationUseCase.MobileNumberVerification, phone, "");
            log.info("OTP sent via {} to: {}", channel, IdentifierUtil.maskPhone(phone));
        });
    }


    private String buildOtpMessage(String otpCode, String facilityName, int expiryMinutes) {
        return String.format(
                "Your verification code from %s is: %s. This code is valid for %d minutes.",
                facilityName, otpCode, expiryMinutes
        );
    }
}
