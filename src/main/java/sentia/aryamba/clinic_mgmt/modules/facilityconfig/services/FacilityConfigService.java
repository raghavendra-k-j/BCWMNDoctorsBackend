package sentia.aryamba.clinic_mgmt.modules.facilityconfig.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilityconfig.entity.FacilityConfigEntity;
import sentia.aryamba.clinic_mgmt.modules.facilityconfig.repos.FacilityConfigRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacilityConfigService {

    private final FacilityConfigRepo facilityConfigRepo;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;

    public Optional<FacilityConfigEntity> findByFacilityId(Long facilityId) {
        return facilityConfigRepo.findByFacilityId(facilityId);
    }

    public FacilityConfigEntity getByFacilityIdOrThrow(Long facilityId) {
        return facilityConfigRepo.findByFacilityId(facilityId)
                .orElseThrow(() -> HttpException.fromError(HttpError.notFound(ms.get(MError.resource_not_found_details, "facility_config", facilityId))));
    }

    @Transactional
    public FacilityConfigEntity upsert(CurrentStaff actor, FacilityConfigEntity entity) {
        boolean isEdit = entity.getConfigId() != null && facilityConfigRepo.existsById(entity.getConfigId());

        // Ensure uniqueness - only one config per facility
        if (!isEdit && facilityConfigRepo.existsByFacilityId(entity.getFacilityId())) {
            throw HttpException.fromError(HttpError.conflict(ms.get(MError.field_invalid, "facility_id")));
        }

        if (!isEdit) {
            if (entity.getConfigId() == null) {
                entity.setConfigId(UUID.randomUUID().toString().replaceAll("-", ""));
            }
            entity.setCreatorAndUpdater(actor.getId());
        } else {
            entity.setActor(actor.getId(), actor.getUsername());
        }

        FacilityConfigEntity oldEntity = isEdit ? auditHelperService.cloneIfEdit(facilityConfigRepo.findById(entity.getConfigId()).orElse(null), true) : null;
        FacilityConfigEntity saved = facilityConfigRepo.save(entity);

        if (isEdit) {
            auditHelperService.auditUpdates(saved, oldEntity, actor);
        }
        return saved;
    }

    @Transactional
    public void deleteByFacilityId(CurrentStaff actor, Long facilityId) {
        var maybeEntity = facilityConfigRepo.findByFacilityId(facilityId);
        if (maybeEntity.isEmpty()) {
            throw HttpException.fromError(HttpError.notFound(ms.get(MError.resource_not_found_details, "facility_config", facilityId)));
        }
        var entity = maybeEntity.get();
        facilityConfigRepo.delete(entity);
        auditHelperService.auditDelete(entity, actor);
    }
}
