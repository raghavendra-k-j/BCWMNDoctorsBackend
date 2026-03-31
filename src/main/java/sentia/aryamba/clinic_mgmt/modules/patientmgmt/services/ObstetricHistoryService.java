package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.service.PatientRiskService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ObstetricHistoryService {

    private final StaffAccessService staffAccessService;
    private final ObstetricHistoryHelper obstetricHistoryHelper;
    private final ObstetricHistoryRepo obstetricHistoryRepo;
    private final AppMessageSource ms;
    private final PatientRepo patientRepo;
    private final PatientRiskService patientRiskService;
    private final CurrentPregnancyRepo currentPregnancyRepo;

    public ObstetricHistoryDetails createObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientObstetricHistoryReq cannot be null");

        ResEither<HttpError, ObstetricHistoryEntity> resEither = doCreateObstetricHistory(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricHistory.create_patientObstetrichistory_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return obstetricHistoryHelper.buildObstetricHistoryFromId(patient.getPatientId(),patient.getPregnancyNo());
    }

    private ResEither<HttpError, ObstetricHistoryEntity> doCreateObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        // TODO: Validate req fields, once confirmed by the team

        boolean riskFound = false;


       /* // Step 1: Fetch max pregnancy no for this patient
        Integer maxPregNo = obstetricHistoryRepo.findMaxPregnancyNo(actor.getBranchId(), req.getPatientId());

        // Step 2: Assign next pregnancy number
        Integer nextPregnancyNo = maxPregNo + 1;
        req.setPregnancyNo(nextPregnancyNo);*/

        // Check for hospital no conflict
        boolean existsByHospitalNo = obstetricHistoryRepo.existsByBranchIdAndPatientIdAndPregnancyNo(actor.getBranchId(), req.getPatientId(),req.getPregnancyNo());
        if (existsByHospitalNo) {
            var error = HttpError.conflict(ms.get(MObstetricHistory.upsert_patientObstetrichistory_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        LocalDate dob = patientRepo.findDobByPatientId(req.getPatientId());

//        validatePregnancyYear(req.getPregnancyYear(),dob);

        // ✅ USE validation result
        ResEither<HttpError, Object> validation =
                validatePregnancyYear(req.getPregnancyYear(), dob);

        if (validation != null && validation.isError()) {
            return ResEither.error(validation.getError());
        }

        // Create obstetric history
        ObstetricHistoryEntity obstetricHistoryEntity = buildObsHisEntity(actor, req);
        if(req.getRisks()!=null)
        {
            String gestationAge = getGestationAge(req.getPatientId());
            for(RiskDTO risk : req.getRisks())
            {
                if(risk.getIsRisk()) {
                    patientRiskService.markPatientRisk(
                            req.getPatientId(),
                            actor.getId(),
                            req.getPregnancyNo(), "",actor);
                    riskFound = true;
                    break;
                }
            }

            if(!riskFound)
            {
               Optional<PatientEntity> patientEntity =  patientRepo.findByPatientId(req.getPatientId());
               if(patientEntity.get().getAgeInYears() >= 35)
               {
                   patientRiskService.markPatientRisk(req.getPatientId(),actor.getId(),req.getPregnancyNo(),gestationAge,actor);
               }
            }
        }
        ObstetricHistoryEntity savedEntity = obstetricHistoryRepo.save(obstetricHistoryEntity);
        return ResEither.value(savedEntity);
    }

    private String getGestationAge(String patientId) {

        Integer currentPregId  = currentPregnancyRepo.findPatientCurrentPregId(patientId);
        if(currentPregId >0) {
            Optional<CurrentPregnancyEntity> currentPregnancyEntity = currentPregnancyRepo.findByPatientIdAndPatientPregId(patientId, currentPregId);
            if(currentPregnancyEntity !=null)
            return currentPregnancyEntity.get().getGetstaionAge();
        }
        return "";
    }

    public List<ObstetricHistoryDetails> getObstetricHistoryById(CurrentActor actor, String patientId) {
        //TODO: Add access control checks if needed
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MObstetricHistory.patient_id_required));
        }

        List<ObstetricHistoryDetails> obstetricHistoryDetails = obstetricHistoryHelper.buildScopedObstetricHistoryList(patientId);

        if (obstetricHistoryDetails == null) {
            throw HttpException.notFound(
                    ms.get(MObstetricHistory.get_patientObstetrichistory_details_failed_title),
                    ms.get(MObstetricHistory.get_patientObstetrichistory_details_failed_details)
            );
        }

        return obstetricHistoryDetails;
    }

    private ObstetricHistoryEntity buildObsHisEntity(CurrentStaff actor, ObstetricHistoryReq req) {
        ObstetricHistoryEntity entity = new ObstetricHistoryEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());;

        entity.setPatientId(req.getPatientId());
        entity.setPregnancyNo(req.getPregnancyNo());
        entity.setPregnancyYear(req.getPregnancyYear());
//        entity.setPregnancyOutcome(req.getPregnancyOutcome());
//        entity.setModeOfDelivery(req.getModeOfDelivery());
//        entity.setBabyWeight(req.getBabyWeight());
//        entity.setBabyGender(req.getBabyGender());
        entity.setGestationalAge(req.getGestationalAge());
        entity.setRisks(req.getRisks());
        entity.setRemarks(req.getRemarks());

        entity.setFetusCount(req.getFetusCount());
        entity.setFetusDetails(req.getFetusDetails());
        entity.setConceptionMode(req.getConceptionMode());


        return entity;
    }


    public ResEither<HttpError, Object> validatePregnancyYear(Year pregnancyYear,
                                                              LocalDate dob) {

        if (pregnancyYear == null || dob == null) {
            return null;
        }

        int dobYear = dob.getYear();

        if (pregnancyYear.getValue() < dobYear) {

            var error = HttpError.conflict(ms.get(MObstetricHistory.patientpregnancyyear_bf_dob_details));
            return ResEither.error(error);

//            throw HttpException.badRequest(ms.get(MObstetricHistory.patientpregnancyyear_bf_dob_title));


         /*   throw HttpException.notFound(
                    ms.get(MObstetricHistory.patientpregnancyyear_bf_dob_title),
                    ms.get(MObstetricHistory.patientpregnancyyear_bf_dob_details)
            );*/

        }

        return null;
    }

}
