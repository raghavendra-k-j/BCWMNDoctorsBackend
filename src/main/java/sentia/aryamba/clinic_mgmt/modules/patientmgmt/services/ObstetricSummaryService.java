package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MObstetricSummary;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricSummaryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ObstetricSummaryService {

    private final StaffAccessService staffAccessService;
    private final ObstetricSummaryHelper patientDetailHelper;
    private final ObstetricSummaryRepo patientRepo;
    private final AppMessageSource ms;


    public ObstetricSummaryDetails createObstetricSummary(CurrentStaff actor, ObstetricSumaryReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientReq cannot be null");

        ResEither<HttpError, ObsSummaryEntity> resEither = doCreatePatient(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricSummary.create_patientobstetricsummary_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return patientDetailHelper.buildObstetricSummaryFromId(patient.getPatientId());
    }

    private ResEither<HttpError, ObsSummaryEntity> doCreatePatient(CurrentStaff actor, ObstetricSumaryReq req) {
        // TODO: Validate req fields, once confirmed by the team

        // Check for hospital no conflict
        boolean existsByHospitalNo = patientRepo.existsByBranchIdAndPatientId(actor.getBranchId(), req.getPatientId());
        if (existsByHospitalNo) {
            var error = HttpError.conflict(ms.get(MObstetricSummary.upsert_patientobstetricsummary_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        // Create patient
        ObsSummaryEntity patientEntity = buildPatientEntity(actor, req);
        ObsSummaryEntity savedEntity = patientRepo.save(patientEntity);
        return ResEither.value(savedEntity);
    }

    public Optional<ObsSummaryEntity> queryObstetricSummary(CurrentStaff staff, Long patientId) {{
        staffAccessService.ensureAuthorized(staff);
       /* if (req == null) {
            req = new QueryMedicalHistoryReq();
        }

        req.normalizePageParams();*/

       /* QueryMedicalHistorySpecs specs = new QueryMedicalHistorySpecs(
                req.getSort(),
                req.getPageNumber(),
                req.getPageSize()
        );
*/
        Optional<ObsSummaryEntity> dbRes = patientRepo.findByPatientId(patientId);

        return dbRes;
    }
    }

    private ObsSummaryEntity buildPatientEntity(CurrentStaff actor, ObstetricSumaryReq req) {
        ObsSummaryEntity entity = new ObsSummaryEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());

        entity.setPatientId(req.getPatientId());
        entity.setGravida(req.getGravida());
        entity.setPara(req.getPara());
        entity.setTotalAbortions(req.getTotalAbortions());
        entity.setTotalTermBirths(req.getTotalTermBirths());
        entity.setTotalLivingChildren(req.getTotalLivingChildren());
        entity.setTotalMiscarriages(req.getTotalMiscarriages());
        entity.setTotalPretermBirths(req.getTotalPretermBirths());
        return entity;
    }
}
