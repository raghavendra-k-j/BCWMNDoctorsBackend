package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Service for sending password reset OTP notifications.
 * Supports EMAIL (when phoneOtpChannel is null), SMS, and WHATSAPP channels.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordResetNotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;

    /**
     * Sends the OTP to the user via the appropriate channel.
     * If phoneOtpChannel is null, sends via email.
     * Otherwise sends via the specified phone channel (SMS/WHATSAPP).
     *
     * @param entity        the password reset entity
     * @param plainOtp      the plain text OTP to send
     * @param expiryMinutes how long the OTP is valid
     */
    public void sendOtp(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        try {
            if (entity.isEmailReset()) {
                sendEmail(entity, plainOtp, expiryMinutes);
                log.info("Password reset OTP sent via EMAIL for resetId: {}", entity.getId());
            } else {
                PhoneOtpChannel channel = entity.getPhoneOtpChannel();
                switch (channel) {
                    case SMS:
                        sendSms(entity, plainOtp, expiryMinutes);
                        break;
                    case WHATSAPP:
                        sendWhatsApp(entity, plainOtp, expiryMinutes);
                        break;
                }
                log.info("Password reset OTP sent via {} for resetId: {}", channel, entity.getId());
            }
        } catch (Exception e) {
            log.error("Failed to send password reset OTP: {}", e.getMessage(), e);
            // Don't throw - the reset entity is already created, user can try resend
        }
    }

    private void sendEmail(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        String subject = "Password Reset Code";
        String body = buildMessageBody(plainOtp, expiryMinutes);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(entity.getEmail());
        req.setSubject(subject);
        req.setBody(body);
        req.setType(EmailType.HTML);
        emailSender.sendEmail(req);
    }

    private void sendSms(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        String message = buildMessageBody(plainOtp, expiryMinutes);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(entity.getPhone());
        req.setMessage(message);
        smsSender.sendSms(req);
    }

    private void sendWhatsApp(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        String message = buildMessageBody(plainOtp, expiryMinutes);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(entity.getPhone());
        req.setMessage(message);
        whatsAppSender.sendWhatsApp(req);
    }

    private String buildMessageBody(String otp, int expiryMinutes) {
        return String.format(
                "Your password reset code is: %s. This code is valid for %d minutes. " +
                "Do not share this code with anyone.",
                otp, expiryMinutes
        );
    }
}
