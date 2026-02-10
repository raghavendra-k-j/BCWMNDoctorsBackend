package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class ObstetricHistoryUpsertService {

    private final ObstetricHistoryRepo obstetricHistoryRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final ObstetricHistoryHelper obstetricHistoryHelper;
    
    
    public ObstetricHistoryDetails updateObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, ObstetricHistoryEntity> updateEither = doUpdateObstetricHistory(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricHistory.update_patientObstetrichistory_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        ObstetricHistoryEntity updatedObstetricHistory = updateEither.getValue();
        return obstetricHistoryHelper.buildObstetricHistory(updatedObstetricHistory);
    }

    private ResEither<HttpError, ObstetricHistoryEntity> doUpdateObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        // Fetch Existing patient

        ObstetricHistoryEntity entity = obstetricHistoryRepo
                .findByPatientIdAndPregnancyNo(req.getPatientId(),req.getPregnancyNo())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MObstetricHistory.patientObstetrichistory_not_found_title, MObstetricHistory.patientObstetrichistory_not_found_details)));
        }

        // Clone for Audit
        ObstetricHistoryEntity oldEntity = entity.clone();

        entity.setPatientId(req.getPatientId());
        entity.setPregnancyNo(req.getPregnancyNo());
        entity.setPregnancyYear(req.getPregnancyYear());
        entity.setGestationalAge(req.getGestationalAge());
        entity.setRisks(req.getRisks());
        entity.setRemarks(req.getRemarks());
        entity.setFetusDetails(req.getFetusDetails());



        // Save
        ObstetricHistoryEntity obsHistoryEntity = obstetricHistoryRepo.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(obsHistoryEntity, oldEntity, actor);
        return ResEither.value(obsHistoryEntity);
    }
}
