package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.MedicalHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;


@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryHelper medicalHistoryHelper;
    private final MedicalHistoryRepo patientMedicalHistoryRepo;
    private final AppMessageSource ms;


    @Transactional
    public MedicalHistoryDetails createMedicalHistory(CurrentStaff actor, MedicalHistoryReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientMedicalHistoryReq cannot be null");

        ResEither<HttpError, MedicalHistoryEntity> resEither = doCreateMedicalHistory(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MMedicalHistory.create_patientmedicalhistory_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return medicalHistoryHelper.buildMedicalHistoryFromId(patient.getPatientId());
    }

    private ResEither<HttpError, MedicalHistoryEntity> doCreateMedicalHistory(CurrentStaff actor, MedicalHistoryReq req) {
        // TODO: Validate req fields, once confirmed by the team

        // Check for hospital no conflict
        boolean existsByHospitalNo = patientMedicalHistoryRepo.existsByBranchIdAndPatientId(actor.getBranchId(), req.getPatientId());
        if (existsByHospitalNo) {
            var error = HttpError.conflict(ms.get(MMedicalHistory.upsert_patientmedicalhistory_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        // Create medical history
        MedicalHistoryEntity medicalHistoryEntity = buildMedHisEntity(actor, req);
        MedicalHistoryEntity savedEntity = patientMedicalHistoryRepo.save(medicalHistoryEntity);
        return ResEither.value(savedEntity);
    }

    private MedicalHistoryEntity buildMedHisEntity(CurrentStaff actor, MedicalHistoryReq req) {
        MedicalHistoryEntity entity = new MedicalHistoryEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());;

        entity.setPatientId(req.getPatientId());
        entity.setPastHistory(req.getPastHistory());
        entity.setPastHistoryHasRisk(req.getPastHistoryHasRisk());
        entity.setPersonalHistory(req.getPersonalHistory());
        entity.setPersonalHistoryHasRisk(req.getPersonalHistoryHasRisk());
        entity.setFamilyHistory(req.getFamilyHistory());
        entity.setFamilyHistoryHasRisk(req.getFamilyHistoryHasRisk());
        entity.setPresentMedication(req.getPresentMedication());
        entity.setAllergies(req.getAllergies());
        entity.setSurgicalHistory(req.getSurgicalHistory());


        return entity;
    }


    public MedicalHistoryDetails getMedicalHistoryById(CurrentActor actor, String patientId) {
        //TODO: Add access control checks if needed
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MMedicalHistory.patient_id_required));
        }
        MedicalHistoryDetails medicalHistoryDetails = medicalHistoryHelper.buildMedicalHistoryFromId(patientId);

        if (medicalHistoryDetails == null) {
            throw HttpException.notFound(
                    ms.get(MMedicalHistory.get_patientmedicalhistory_details_failed_title),
                    ms.get(MMedicalHistory.get_patientmedicalhistory_details_failed_details)
            );
        }

        return medicalHistoryDetails;
    }
/*
    public MedicalHistoryDetails getAllergies(CurrentStaff actor, String allergies) {

        MedicalHistoryDetails medicalHistoryDetails = medicalHistoryHelper.buildScopedMedicalHistoryDetailsAllergies(
                allergies
        );

        return medicalHistoryDetails;

    }*/
}
