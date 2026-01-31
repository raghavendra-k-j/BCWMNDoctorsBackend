package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import jakarta.transaction.Transactional;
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
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryResponse;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricSummaryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class ObstetricSummaryService {

    private final StaffAccessService staffAccessService;
    private final ObstetricSummaryHelper obstetricSummaryHelper;
    private final ObstetricSummaryRepo obstetricSummaryRepo;
    private final AppMessageSource ms;


    public ObstetricSummaryDetails createObstetricSummary(CurrentStaff actor, ObstetricSumaryReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientReq cannot be null");

        ResEither<HttpError, ObsSummaryEntity> resEither = doCreateObsSummary(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricSummary.create_patientobstetricsummary_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return obstetricSummaryHelper.buildObstetricSummaryFromId(patient.getPatientId());
    }

    private ResEither<HttpError, ObsSummaryEntity> doCreateObsSummary(CurrentStaff actor, ObstetricSumaryReq req) {
        // TODO: Validate req fields, once confirmed by the team

        // Check for hospital no conflict
        boolean existsByPatient = obstetricSummaryRepo.existsByBranchIdAndPatientId(actor.getBranchId(), req.getPatientId());
        if (existsByPatient) {
            var error = HttpError.conflict(ms.get(MObstetricSummary.upsert_patientobstetricsummary_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        // Create patient
        ObsSummaryEntity obsSummaryEntity = ObsSummaryEntity(actor, req);
        ObsSummaryEntity savedEntity = obstetricSummaryRepo.save(obsSummaryEntity);
        return ResEither.value(savedEntity);
    }



    private ObsSummaryEntity ObsSummaryEntity(CurrentStaff actor, ObstetricSumaryReq req) {
        ObsSummaryEntity entity = new ObsSummaryEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());;

        entity.setPatientId(req.getPatientId());
        entity.setGravida(req.getGravida());
        entity.setPara(req.getPara());
        entity.setTotalAbortions(req.getTotalAbortions());
        entity.setTotalTermBirths(req.getTotalTermBirths());
        entity.setTotalLivingChildren(req.getTotalLivingChildren());
        entity.setTotalMiscarriages(req.getTotalMiscarriages());
        entity.setTotalPretermBirths(req.getTotalPretermBirths());
        entity.setEctopic(req.getEctopic());
        return entity;
    }


    public ObstetricSummaryDetails getObstetricSummaryById(CurrentActor actor, String patientId) {
        //TODO: Add access control checks if needed
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MObstetricSummary.patient_id_required));
        }

        ObstetricSummaryDetails obstetricSummaryDetails = obstetricSummaryHelper.buildScopedObsSummaryDetails(

                patientId
        );

        if (obstetricSummaryDetails == null) {
            throw HttpException.notFound(
                    ms.get(MObstetricSummary.get_patientobstetricsummary_details_failed_title),
                    ms.get(MObstetricSummary.get_patientobstetricsummary_details_failed_details)
            );
        }

        return obstetricSummaryDetails;
    }


    @Transactional
    public ObstetricSummaryResponse getSummaryByPatientId(String patientId) {

        return obstetricSummaryRepo.findByPatientId(patientId)
                .map(entity -> new ObstetricSummaryResponse(
                        entity.getGravida(),
                        entity.getPara(),
                        entity.getTotalAbortions(),
                        entity.getTotalLivingChildren()
                ))
                .orElse(new ObstetricSummaryResponse(0, 0, 0, 0));
    }
}
