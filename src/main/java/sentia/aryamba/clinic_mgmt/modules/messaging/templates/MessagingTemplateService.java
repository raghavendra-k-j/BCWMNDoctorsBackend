package sentia.aryamba.clinic_mgmt.modules.messaging.templates;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Validated
public class MessagingTemplateService {

    private final MessagingTemplateRepo messagingTemplateRepo;

    public MessagingTemplateEntity templateByKey(@NotNull Long facilityId, @NotNull @NotBlank String templateKey) {
        return messagingTemplateRepo.findByFacilityIdAndTemplateKey(facilityId, templateKey).orElseGet(() -> messagingTemplateRepo.findDefaultTemplateByTemplateKey(templateKey).orElse(null));
    }

    public MessagingTemplateEntity requireTemplateByKey(@NotNull Long facilityId, @NotNull @NotBlank String templateKey) {
        return Optional.ofNullable(templateByKey(facilityId, templateKey)).orElseThrow(() -> new IllegalStateException("Messaging template not found for key: " + templateKey));
    }
}

