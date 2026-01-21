package sentia.aryamba.clinic_mgmt.modules.webpage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class WebPageService {

    private final WebPageRepo webPageRepo;
    private final StaffAccessService staffAccessService;
    private final WebPageDetailHelper webPageDetailHelper;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;

    @Transactional
    public WebPageDetails updateWebpage(
            @NotNull CurrentStaff actor,
            @NotNull Long facilityId,
            @NotNull Long webpageId,
            @Valid WebPageUpsertReq req) {

        StringTrimmer.trimAllStringsToNull(req);
        staffAccessService.ensureAuthorized(actor);

        var existing = webPageRepo
                .findByFacilityIdAndWebpageId(facilityId, webpageId)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MError.resource_not_found_title),
                        ms.get(MError.resource_not_found_details)
                ));
        WebPageEntity oldEntity = existing.clone();

        existing.setTitle(req.getTitle());
        existing.setSubtitle(req.getSubtitle());
        existing.setContent(req.getContent());
        existing.setUpdatedBy(actor.getId());;
        existing.setUpdatedAt(LocalDateTime.now());

        existing = webPageRepo.save(existing);

        auditHelperService.auditUpdates(existing, oldEntity, actor);

        return webPageDetailHelper.buildWebPageDetailsFromEntity(existing);
    }

    public WebPageDetails getWebpageByFacilityAndSlug(@NotNull Long facilityId, @NotNull String webpageSlug) {
        var entity = webPageRepo
                .findByFacilityIdAndWebpageSlug(facilityId, webpageSlug)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MError.resource_not_found_title),
                        ms.get(MError.resource_not_found_details)
                ));
        return webPageDetailHelper.buildWebPageDetailsFromEntity(entity);
    }

    public WebPageDetails getWebpageById(@NotNull Long facilityId, @NotNull Long webpageId) {
        var entity = webPageRepo
                .findByFacilityIdAndWebpageId(facilityId, webpageId)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MError.resource_not_found_title),
                        ms.get(MError.resource_not_found_details)
                ));
        return webPageDetailHelper.buildWebPageDetailsFromEntity(entity);
    }
}
