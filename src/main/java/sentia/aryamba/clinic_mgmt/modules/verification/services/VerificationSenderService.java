package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Service responsible for sending verification codes via different channels.
 * Supports EMAIL, SMS, and WHATSAPP channels.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class VerificationSenderService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;

    /**
     * Sends a verification message via the appropriate channel (EMAIL, SMS, or WhatsApp).
     *
     * @param entity        the verification entity containing recipient and code details
     * @param expiryMinutes the validity period of the code in minutes
     * @throws RuntimeException if message sending fails
     */
    public void sendMessage(@NotNull VerificationEntity entity, int expiryMinutes) {
        log.debug("Sending message");
//        PhoneOtpChannel channel = entity.getPhoneOtpChannel();
//        try {
//            switch (entity.getEmail() != null) {
//                case EMAIL:
//                    sendEmail(entity, expiryMinutes);
//                    break;
//                case SMS:
//                    sendSms(entity, expiryMinutes);
//                    break;
//                case WHATSAPP:
//                    sendWhatsApp(entity, expiryMinutes);
//                    break;
//                default:
//                    log.warn("Unsupported channel: {}", entity.getPhoneOtpChannel());
//            }
//        } catch (Exception e) {
//            log.error("Failed to send verification message via {}: {}", entity.getPhoneOtpChannel(), e.getMessage(), e);
//            throw new RuntimeException("Failed to send verification message. Please try again later.");
//        }
    }

//    private void sendEmail(VerificationEntity entity, int expiryMinutes) {
//        String subject = "Your Verification Code";
//        String body = "Your verification code is: " + entity.getCode() + ". Valid for " + expiryMinutes + " minutes.";
//        EmailSenderReq req = new EmailSenderReq();
//        req.setTo(entity.getIdentifier());
//        req.setSubject(subject);
//        req.setBody(body);
//        req.setType(EmailType.HTML);
//        emailSender.sendEmail(req);
//    }
//
//    private void sendSms(VerificationEntity entity, int expiryMinutes) {
//        String message = "Your verification code is: " + entity.getCode() + ". Valid for " + expiryMinutes + " minutes.";
//        SmsSenderReq req = new SmsSenderReq();
//        req.setTo(entity.getIdentifier());
//        req.setMessage(message);
//        smsSender.sendSms(req);
//    }
//
//    private void sendWhatsApp(VerificationEntity entity, int expiryMinutes) {
//        String message = "Your verification code is: " + entity.getCode() + ". Valid for " + expiryMinutes + " minutes.";
//        WhatsAppSenderReq req = new WhatsAppSenderReq();
//        req.setTo(entity.getIdentifier());
//        req.setMessage(message);
//        whatsAppSender.sendWhatsApp(req);
//    }
}