package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.entities.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.notification.services.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for sending password reset OTP notifications via Email, SMS, or WhatsApp.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordResetNotificationService {

    private final MessagingTemplateService messagingTemplateService;
    private final EmailSender emailSender;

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
        emailSender.sendEmail(toEmail, subject, body);
    }

    private void sendSms(Long facilityId, String toPhone, Map<String, Object> context) {

    }

    private void sendWhatsApp(Long facilityId, String toPhone, Map<String, Object> context) {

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
