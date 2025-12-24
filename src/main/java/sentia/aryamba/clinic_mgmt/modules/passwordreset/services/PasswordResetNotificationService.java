package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailTemplateContent;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailTemplateHelper;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsTemplateHelper;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppTemplateHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for sending password reset OTP notifications via Email, SMS, or WhatsApp.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordResetNotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;
    private final EmailTemplateHelper emailTemplateHelper;
    private final SmsTemplateHelper smsTemplateHelper;
    private final WhatsAppTemplateHelper whatsAppTemplateHelper;

    private static final String EMAIL_TEMPLATE = "password-reset.html";
    private static final String SMS_TEMPLATE = "password-reset.txt";
    private static final String WHATSAPP_TEMPLATE = "password-reset.txt";

    // #region Public API

    /**
     * Sends the OTP to the user via the appropriate channel.
     */
    public void sendOtp(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        try {
            Map<String, Object> context = buildContext(plainOtp, expiryMinutes);

            if (entity.isEmailReset()) {
                sendEmail(entity.getEmail(), context);
            } else {
                PhoneOtpChannel channel = entity.getPhoneOtpChannel();
                switch (channel) {
                    case SMS -> sendSms(entity.getPhone(), context);
                    case WHATSAPP -> sendWhatsApp(entity.getPhone(), context);
                }
            }
        } catch (Exception e) {
            log.error("Failed to send password reset OTP: {}", e.getMessage(), e);
            // Don't throw - the reset entity is already created, user can try resend
        }
    }

    // #endregion

    // #region Private Helpers

    private Map<String, Object> buildContext(String otp, int expiryMinutes) {
        Map<String, Object> context = new HashMap<>();
        context.put("otp", otp);
        context.put("expiryMinutes", expiryMinutes);
        return context;
    }

    private void sendEmail(String toEmail, Map<String, Object> context) {
        EmailTemplateContent content = emailTemplateHelper.loadAndRender(EMAIL_TEMPLATE, context);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(toEmail);
        req.setSubject(content.getSubject());
        req.setBody(content.getBody());
        req.setType(EmailType.HTML);

        emailSender.sendEmail(req);
    }

    private void sendSms(String toPhone, Map<String, Object> context) {
        String message = smsTemplateHelper.loadAndRender(SMS_TEMPLATE, context);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        smsSender.sendSms(req);
    }

    private void sendWhatsApp(String toPhone, Map<String, Object> context) {
        String message = whatsAppTemplateHelper.loadAndRender(WHATSAPP_TEMPLATE, context);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        whatsAppSender.sendWhatsApp(req);
    }

    // #endregion
}
