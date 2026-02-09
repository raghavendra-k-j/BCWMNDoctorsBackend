package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateMissingException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;

/**
 * Async Email OTP Delivery Service.
 * Sends OTP emails using Thymeleaf templates.
 * Runs in verificationEmailExecutor thread pool.
 * Extends AbstractOtpDeliveryService for status tracking.
 */
@Slf4j
@Service
public class EmailOtpDeliveryService extends AbstractOtpDeliveryService {

    private final EmailSender emailSender;
    private final MessagingTemplateService templateService;
    private final SpringTemplateEngine templateEngine;

    public EmailOtpDeliveryService(
            AppMessageSource ms,
            EmailSender emailSender,
            OtpRepo otpRepo,
            MessagingTemplateService templateService,
            FacilityRepo facilityRepo,
            SpringTemplateEngine templateEngine
    ) {
        super(otpRepo, facilityRepo, ms);
        this.emailSender = emailSender;
        this.templateService = templateService;
        this.templateEngine = templateEngine;
    }

    /**
     * Asynchronously sends the OTP email and updates the delivery status.
     * 
     * @param otpId The ID of the OTP entity to process
     * @param email The recipient email address
     * @param otpCode The OTP code to send
     * @param facilityId The facility ID for template lookup and context
     */
    @Async("verificationEmailExecutor")
    public void sendOtpEmailAsync(Long otpId, String email, String otpCode, Long facilityId) {
        processDelivery(otpId, "Email delivery", () -> {
            // Build Thymeleaf context
            Context context = buildContext(facilityId, otpCode);

            // Load template - throw exception if not found
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, MessageTemplateKeys.EMAIL_VERIFICATION);
            if (template == null) {
                throw new MessagingTemplateMissingException(
                    MessageTemplateKeys.EMAIL_VERIFICATION,
                    facilityId
                );
            }

            // Process template with Thymeleaf
            String subject = templateEngine.process(template.getSubject(), context);
            String content = templateEngine.process(template.getContent(), context);

            if (subject == null || subject.isBlank()) {
                throw new MessagingTemplateMissingException(
                    MessageTemplateKeys.EMAIL_VERIFICATION,
                    facilityId,
                    "Subject is missing or empty."
                );
            }

            if (content == null || content.isBlank()) {
                throw new MessagingTemplateMissingException(
                    MessageTemplateKeys.EMAIL_VERIFICATION,
                    facilityId,
                    "Content is missing or empty."
                );
            }

            // Send Email
            EmailSenderReq req = new EmailSenderReq(
                email,
                subject,
                content,
                EmailType.HTML
            );

            emailSender.sendEmail(req);
        });
    }

    /**
     * Builds the Thymeleaf context with all available variables.
     * @throws sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException if facility is not found
     */
    private Context buildContext(Long facilityId, String otpCode) {
        Context context = new Context();
        
        // Add OTP
        context.setVariable("otp", otpCode);
        
        // Add facility name - facility must exist
        context.setVariable("facilityName", getFacilityName(facilityId));
        
        return context;
    }


}
