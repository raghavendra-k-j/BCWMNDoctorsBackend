package sentia.aryamba.clinic_mgmt.modules.notification.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.notification.exceptions.MessagingTemplateMissingException;
import sentia.aryamba.clinic_mgmt.modules.notification.entities.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.notification.repos.MessagingTemplateRepo;

import java.util.Optional;

/**
 * Manages messaging templates with facility override support.
 */
@Service
@RequiredArgsConstructor
@Validated
public class MessagingTemplateService {

    private final MessagingTemplateRepo messagingTemplateRepo;

    /**
     * Retrieves template for facility with fallback to global default.
     */
    public MessagingTemplateEntity templateByKey(@NotNull Long facilityId, @NotNull @NotBlank String templateKey) {
        return messagingTemplateRepo.findByFacilityIdAndTemplateKey(facilityId, templateKey)
                .orElseGet(() -> messagingTemplateRepo.findByFacilityIdIsNullAndTemplateKey(templateKey).orElse(null));
    }

    /**
     * Retrieves template for facility, throws if not found.
     */
    public MessagingTemplateEntity requireTemplateByKey(@NotNull Long facilityId, @NotNull @NotBlank String templateKey) {
        return Optional.ofNullable(templateByKey(facilityId, templateKey))
                .orElseThrow(() -> new MessagingTemplateMissingException(templateKey, facilityId));
    }
}
