package sentia.aryamba.clinic_mgmt.modules.usertoken;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateMissingException;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Service for sending login token notifications to Staff and Patients.
 * Sends email notifications with a one-click login link containing the token.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class UserTokenNotificationService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final FacilityRepo facilityRepo;
    private final MessagingTemplateService templateService;
    private final TemplateEngine templateEngine;
    private final EmailSender emailSender;
    private final AppLinkService appLinkService;

    /**
     * Send login token notification to a staff member.
     */
    @Async
    public void sendToStaff(@NotNull Long staffId, @NotNull UserTokenEntity userToken) {
        sendTokenNotification(() -> staffRepo.findByStaffIdAndIsActiveTrue(staffId), staff -> new UserInfo(staff.getFullName(), staff.getEmail(), staff.getFacilityId()), MessageTemplateKeys.EMAIL_ACCOUNT_SETUP_STAFF, userToken, UserType.STAFF, staffId);
    }

    /**
     * Send login token notification to a patient.
     */
    @Async
    public void sendToPatient(Long patientId, UserTokenEntity userToken) {
        sendTokenNotification(() -> patientRepo.findByPatientIdAndIsActiveTrue(patientId), patient -> new UserInfo(patient.getName(), patient.getEmail(), patient.getFacilityId()), MessageTemplateKeys.EMAIL_ACCOUNT_SETUP_PATIENT, userToken, UserType.PATIENT, patientId);
    }

    /**
     * Generic method to send token notification to any user type.
     */
    private <T> void sendTokenNotification(Supplier<Optional<T>> userFetcher, Function<T, UserInfo> userInfoExtractor, String templateKey, UserTokenEntity userToken, UserType userType, Long userId) {
        try {
            T user = userFetcher.get().orElse(null);
            if (user == null) {
                log.debug("Cannot send token notification: {} {} not found", userType.getValue(), userId);
                return;
            }

            UserInfo userInfo = userInfoExtractor.apply(user);
            if (StringUtils.isBlank(userInfo.email)) {
                log.debug("No email address for {} {}, skipping token notification", userType.getValue(), userId);
                return;
            }

            Context context = buildContext(userInfo, userToken, userType);
            sendEmail(userInfo.facilityId, userType, userId, userInfo.email, templateKey, context);
            log.debug("Login token notification sent to {}: {}", userType.getValue(), userId);
        } catch (Exception e) {
            log.error("Failed to send login token notification to {} {}: {}", userType.getValue(), userId, e.getMessage(), e);
        }
    }

    /**
     * Build Thymeleaf context for token email.
     */
    private Context buildContext(UserInfo userInfo, UserTokenEntity userToken, UserType userType) {
        String facilityName = facilityRepo.findById(userInfo.facilityId).map(FacilityEntity::getName).orElseThrow(() -> new DataInConsistentException("Facility not found: " + userInfo.facilityId));

        Context context = new Context();
        context.setVariable("userName", userInfo.name);
        context.setVariable("userEmail", userInfo.email);
        context.setVariable("userType", userType.getValue());
        context.setVariable("loginLink", appLinkService.getTokenLoginUrl(userToken.getFacilityId(), userToken.getToken()));
        context.setVariable("token", userToken.getToken());
        context.setVariable("expiresAt", userToken.getExpiresAt());
        context.setVariable("facilityName", facilityName);
        return context;
    }

    /**
     * Send email using Thymeleaf template.
     */
    private void sendEmail(Long facilityId, UserType userType, Long userId, String email, String templateKey, Context context) {
        try {
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, templateKey);
            if (template == null) {
                throw new MessagingTemplateMissingException(templateKey, facilityId, "Email template not found");
            }

            String subject = templateEngine.process(template.getSubject(), context);
            String content = templateEngine.process(template.getContent(), context);

            if (StringUtils.isBlank(subject) || StringUtils.isBlank(content)) {
                throw new MessagingTemplateMissingException(templateKey, facilityId, "Email subject or content is blank after rendering");
            }

            EmailSenderReq req = new EmailSenderReq();
            req.setTo(email);
            req.setSubject(subject);
            req.setBody(content);
            req.setType(EmailType.HTML);

            var result = emailSender.sendEmail(req);
            if (!result.isSuccess()) {
                log.debug("Failed to send token email to {} ({} {}) reason: {}", email, userType.getValue(), userId, result.getMessage());
            } else {
                log.debug("Token email sent successfully to {} ({} {}) using template {}", email, userType.getValue(), userId, templateKey);
            }
        } catch (Exception e) {
            log.error("Failed to send token email to {} ({} {}): {}", email, userType.getValue(), userId, e.getMessage(), e);
        }
    }

    /**
     * Internal record to hold user information.
     */
    private record UserInfo(String name, String email, Long facilityId) {
    }
}