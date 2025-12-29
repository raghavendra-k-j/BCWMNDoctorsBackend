package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupNotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;
    private final SpringTemplateEngine templateEngine;
    private final MessagingTemplateService messagingTemplateService;

    @Async
    public void sendEmail(@NotNull Long facilityId,
                          @NotNull @NotBlank String email,
                          @NotNull @NotBlank String templateKey,
                          @NotNull Context context) {

        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, templateKey);

        String subject = templateEngine.process(template.getSubject(), context);
        String body = templateEngine.process(template.getContent(), context);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(email);
        req.setSubject(subject);
        req.setBody(body);
        req.setType(EmailType.HTML);

        emailSender.sendEmail(req);
        log.debug("Email sent to {} using template {}", email, templateKey);
    }

    @Async
    public void sendSms(@NotNull Long facilityId,
                        @NotNull @NotBlank String phone,
                        @NotNull @NotBlank String templateKey,
                        @NotNull Context context) {

        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, templateKey);

        String message = templateEngine.process(template.getContent(), context);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(phone);
        req.setMessage(message);

        smsSender.sendSms(req);
        log.debug("SMS sent to {} using template {}", phone, templateKey);
    }

    @Async
    public void sendWhatsApp(@NotNull Long facilityId,
                             @NotNull @NotBlank String phone,
                             @NotNull @NotBlank String templateKey,
                             @NotNull Context context) {

        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, templateKey);

        String message = templateEngine.process(template.getContent(), context);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(phone);
        req.setMessage(message);

        whatsAppSender.sendWhatsApp(req);
        log.debug("WhatsApp sent to {} using template {}", phone, templateKey);
    }
}