package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.MessagingTemplateMissingException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.constants.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.OtpConst;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpDeliveryStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;

/**
 * Service to handle asynchronous delivery of OTP emails.
 * Uses Thymeleaf for template processing.
 * Runs in a separate thread pool to avoid blocking the main transaction.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailOtpDeliveryService {

    private final AppMessageSource ms;
    private final EmailSender emailSender;
    private final OtpRepo otpRepo;
    private final MessagingTemplateService templateService;
    private final FacilityRepo facilityRepo;
    private final SpringTemplateEngine templateEngine;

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
        log.debug("Starting async email delivery for OTP ID: {}", otpId);

        OtpEntity otpEntity = otpRepo.findById(otpId).orElse(null);
        if (otpEntity == null) {
            log.error("OTP entity not found for ID: {}. Skipping email delivery.", otpId);
            return;
        }

        try {
            // Update status to submitted
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.SUBMITTED);
            otpRepo.save(otpEntity);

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

            // Update success status
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERED);
            otpRepo.save(otpEntity);
            log.info("OTP email delivered successfully for OTP ID: {} to: {}", otpId, IdentifierUtil.maskEmail(email));

        } catch (MessagingTemplateMissingException e) {
            log.error("Template error for OTP ID: {}: {}", otpId, e.getMessage());
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.SUBMISSION_FAILED);
            otpEntity.setDeliveryFailReason("Template missing/invalid: " + e.getMessage());
            otpRepo.save(otpEntity);
            throw e; // Re-throw so it's visible in logs

        } catch (Exception e) {
            log.error("Failed to send OTP email for ID: {}", otpId, e);
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERY_FAILED);
            otpEntity.setDeliveryFailReason(truncateReason(e.getMessage()));
            otpRepo.save(otpEntity);
        }
    }

    /**
     * Builds the Thymeleaf context with all available variables.
     * @throws DataInconsistencyException if facility is not found
     */
    private Context buildContext(Long facilityId, String otpCode) {
        Context context = new Context();
        
        // Add OTP
        context.setVariable("otp", otpCode);
        
        // Add facility name - facility must exist
        FacilityEntity facility = facilityRepo.findById(facilityId).orElse(null);
        if (facility == null || facility.getName() == null || facility.getName().isBlank()) {
            throw new DataInConsistentException(
                ms.get(MIdentityAccess.email_otp_delivery_facility_not_found_detail)
            );
        }
        context.setVariable("facilityName", facility.getName());
        
        return context;
    }

    /**
     * Truncate reason to fit in database column.
     */
    private String truncateReason(String reason) {
        if (reason == null) {
            return ms.get(MIdentityAccess.email_otp_delivery_unknown_error_detail);
        }
        int maxLength = OtpConst.MAX_DELIVERY_FAIL_REASON_LENGTH;
        return reason.length() > maxLength ? reason.substring(0, maxLength) : reason;
    }
}
