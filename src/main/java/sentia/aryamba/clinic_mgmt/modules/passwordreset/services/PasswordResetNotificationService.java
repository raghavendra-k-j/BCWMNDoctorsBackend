package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateKeys;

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
    private final MessagingTemplateService messagingTemplateService;

    // #region Public API

    /**
     * Sends the OTP to the user via the appropriate channel.
     */
    public void sendOtp(PasswordResetEntity entity, String plainOtp, int expiryMinutes) {
        try {
            Map<String, Object> context = buildContext(plainOtp, expiryMinutes);
            Long facilityId = entity.getFacilityId();

            if (entity.isEmailReset()) {
                sendEmail(facilityId, entity.getEmail(), context);
            } else {
                PhoneOtpChannel channel = entity.getPhoneOtpChannel();
                switch (channel) {
                    case SMS -> sendSms(facilityId, entity.getPhone(), context);
                    case WHATSAPP -> sendWhatsApp(facilityId, entity.getPhone(), context);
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

    private void sendEmail(Long facilityId, String toEmail, Map<String, Object> context) {
        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, MessageTemplateKeys.EMAIL_PASSWORD_RESET);

        String subject = renderTemplate(template.getSubject(), context);
        String body = renderTemplate(template.getContent(), context);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(toEmail);
        req.setSubject(subject);
        req.setBody(body);
        req.setType(EmailType.HTML);

        emailSender.sendEmail(req);
    }

    private void sendSms(Long facilityId, String toPhone, Map<String, Object> context) {
        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, MessageTemplateKeys.SMS_PASSWORD_RESET);
        String message = renderTemplate(template.getContent(), context);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        smsSender.sendSms(req);
    }

    private void sendWhatsApp(Long facilityId, String toPhone, Map<String, Object> context) {
        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, MessageTemplateKeys.WHATSAPP_PASSWORD_RESET);
        String message = renderTemplate(template.getContent(), context);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        whatsAppSender.sendWhatsApp(req);
    }

    private String renderTemplate(String templateContent, Map<String, Object> context) {
        if (templateContent == null) return "";
        String result = templateContent;
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = String.valueOf(entry.getValue());
            result = result.replace(placeholder, value);
        }
        return result;
    }

    // #endregion
}
