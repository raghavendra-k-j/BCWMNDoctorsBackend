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
import sentia.aryamba.clinic_mgmt.modules.notification.entities.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.notification.services.MessagingTemplateService;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupNotificationService {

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
        log.debug("Email sent to {} using template {}", email, templateKey);
    }

    @Async
    public void sendSms(@NotNull Long facilityId,
                        @NotNull @NotBlank String phone,
                        @NotNull @NotBlank String templateKey,
                        @NotNull Context context) {

        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, templateKey);
        log.debug("SMS sent to {} using template {}", phone, templateKey);
    }

    @Async
    public void sendWhatsApp(@NotNull Long facilityId,
                             @NotNull @NotBlank String phone,
                             @NotNull @NotBlank String templateKey,
                             @NotNull Context context) {
        MessagingTemplateEntity template = messagingTemplateService.requireTemplateByKey(facilityId, templateKey);
        String message = templateEngine.process(template.getContent(), context);
        log.debug("WhatsApp sent to {} using template {}", phone, templateKey);
    }
}