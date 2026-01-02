package sentia.aryamba.clinic_mgmt.modules.webpage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WebPageDetailHelper {

    private final WebPageRepo webPageRepo;
    private final StaffActorService staffActorService;

    public WebPageDetails buildWebPageDetailsFromId(Long webpageId) {
        if (webpageId == null) return null;
        Optional<WebPageEntity> opt = webPageRepo.findById(webpageId);
        return buildWebPageDetailsFromEntity(opt.orElse(null));
    }

    public WebPageDetails buildWebPageDetailsFromEntity(WebPageEntity entity) {
        if (entity == null) return null;
        WebPageDetails details = new WebPageDetails();
        details.setWebpageId(entity.getWebpageId());
        details.setFacilityId(entity.getFacilityId());
        details.setWebpageSlug(entity.getWebpageSlug());
        details.setPageVersion(entity.getPageVersion());
        details.setTitle(entity.getTitle());
        details.setSubtitle(entity.getSubtitle());
        details.setContent(entity.getContent());
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();
        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);

        return details;
    }
}
