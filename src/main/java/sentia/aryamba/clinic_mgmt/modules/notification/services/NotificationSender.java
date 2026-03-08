package sentia.aryamba.clinic_mgmt.modules.notification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.notification.templateengine.EmailTemplateProcessor;
import sentia.aryamba.clinic_mgmt.modules.notification.templateengine.NotificationContextBuilder;
import sentia.aryamba.clinic_mgmt.modules.notification.templateengine.ProcessedEmailTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class NotificationSender {

    private final EmailSender emailSender;
    private final NotificationChannelRepository notificationChannelRepo;
    private final EmailTemplateProcessor emailTemplateProcessor;
    private final NotificationContextBuilder notificationContextBuilder;


    public void sendNotification(
            @NotBlank String code,
            @NotNull @Valid NotificationRecipient recipient,
            Object contextDto
    ) {
        log.debug("Preparing to send notification for code: {}, recipient: {}", code, recipient);

        // Fetch the channel configuration for the use case
        var notificationChannel = notificationChannelRepo.findByNotifCode(code).orElseThrow();

        // Send Email notification if enabled
        boolean isEmailEnabled = Boolean.TRUE.equals(notificationChannel.getNotifEmailEnabled());
        if (isEmailEnabled) {
            String email = StringUtils.trimToNull(recipient.getEmail());
            if (email != null) {
                log.debug("Email notification enabled. Sending email to: {}", email);
                Context emailContext = notificationContextBuilder.buildEmailContext(contextDto);
                ProcessedEmailTemplate processedEmailTemplate = emailTemplateProcessor.process(notificationChannel.getNotifEmailTemplateId(), emailContext);
                emailSender.sendEmail(email, processedEmailTemplate.subject(), processedEmailTemplate.content());
            }
        }
    }


    @Async
    public void sendNotificationAsync(
            @NotBlank String code,
            @NotNull @Valid NotificationRecipient recipient,
            Object contextDto
    ) {
        sendNotification(code, recipient, contextDto);
    }
}