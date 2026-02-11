package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CurrentPregnancyService {

    private final StaffAccessService staffAccessService;
    private final CurrentPregnancyHelper currentPregnancyHelper;
    private final CurrentPregnancyRepo currentPregnancyRepo;
    private final AppMessageSource ms;
    
    
    public CurrentPregnancyDetails createCurrentPregnancy(CurrentStaff actor, CurrentPregnancyReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientCurrentPregnancyReq cannot be null");

        ResEither<HttpError, CurrentPregnancyEntity> resEither = doCreatePregnancy(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MCurrentPregnancy.create_patientpregnancy_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return currentPregnancyHelper.buildPregnancyFromId(patient.getPatientId(),patient.getPatientPregId());
    }

    private ResEither<HttpError, CurrentPregnancyEntity> doCreatePregnancy(CurrentStaff actor, CurrentPregnancyReq req) {
        // TODO: Validate req fields, once confirmed by the team


        // Step 1: Fetch max pregnancy no for this patient
        Integer maxPatientPregId = currentPregnancyRepo.findPatientMaxPregId( req.getPatientId());


        // Step 2: Assign next pregnancy number
        Integer patientPregId = maxPatientPregId + 1;
        req.setPatientPregId(patientPregId);


        // Check for hospital no conflict
        boolean existsByPatientIdAndPregId = currentPregnancyRepo.existsByPatientIdAndPatientPregId(req.getPatientId(),req.getPatientPregId());
        if (existsByPatientIdAndPregId) {
            var error = HttpError.conflict(ms.get(MCurrentPregnancy.upsert_patientpregnancy_hospital_no_conflict_details));
            return ResEither.error(error);
        }



        // Create current pregnancy
        CurrentPregnancyEntity CurrentPregnancyEntity = buildCurrentPregnancyEntity(actor, req);
        CurrentPregnancyEntity savedEntity = currentPregnancyRepo.save(CurrentPregnancyEntity);
        return ResEither.value(savedEntity);
    }

    private CurrentPregnancyEntity buildCurrentPregnancyEntity(CurrentStaff actor, CurrentPregnancyReq req) {
        CurrentPregnancyEntity entity = new CurrentPregnancyEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());;

        entity.setPatientId(req.getPatientId());
        entity.setPatientPregId(req.getPatientPregId());
        entity.setLmpDate(req.getLmpDate());
        entity.setEddDate(req.getEddDate());
        entity.setScanEDD(req.getScanEDD());
        entity.setGetstaionAge(req.getGestationAge());
        entity.setEndDate(req.getEndDate());
        entity.setOutCome(req.getOutCome());
        entity.setConceptionMode(req.getConceptionMode());



        return entity;
    }


    public CurrentPregnancyDetails getCurrentPregnancyById(CurrentActor staff, String patientId, Integer patientPregId) {
//        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        CurrentPregnancyDetails currentPregnancyDetails = currentPregnancyHelper.buildScopedCurrentPregnancyDetails(

                patientId,patientPregId
        );

        if (currentPregnancyDetails == null) {
            throw HttpException.notFound(
                    ms.get(MCurrentPregnancy.get_patientpregnancy_details_failed_title),
                    ms.get(MCurrentPregnancy.get_patientpregnancy_details_failed_details)
            );
        }

        return currentPregnancyDetails;
    }

    public List<CurrentPregnancyDetails> getPregnancyById(CurrentActor staff, String patientId) {
//        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<CurrentPregnancyDetails> pregnancyDetailsList = currentPregnancyHelper.buildScopedPregnancyDetails(

                patientId
        );

        if (pregnancyDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MCurrentPregnancy.get_patientpregnancy_details_failed_title),
                    ms.get(MCurrentPregnancy.get_patientpregnancy_details_failed_details)
            );
        }

        return pregnancyDetailsList;
    }
}
