package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientMedicalHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryMedicalHistorySpecs;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryHelper patientDetailHelper;
    private final PatientMedicalHistoryRepo patientMedicalHistoryRepo;
    private final AppMessageSource ms;


    @Transactional
    public MedicalHistoryDetails createMedicalHistory(CurrentStaff actor, MedicalHistoryReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientMedicalHistoryReq cannot be null");

        ResEither<HttpError, MedicalHistoryEntity> resEither = doCreatePatient(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MMedicalHistory.create_patientmedicalhistory_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return patientDetailHelper.buildPatientDetailsFromId(patient.getPatientId());
    }

    private ResEither<HttpError, MedicalHistoryEntity> doCreatePatient(CurrentStaff actor, MedicalHistoryReq req) {
        // TODO: Validate req fields, once confirmed by the team

        // Check for hospital no conflict
        boolean existsByHospitalNo = patientMedicalHistoryRepo.existsByBranchIdAndPatientId(actor.getBranchId(), req.getPatientId());
        if (existsByHospitalNo) {
            var error = HttpError.conflict(ms.get(MMedicalHistory.upsert_patientmedicalhistory_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        // Create patient
        MedicalHistoryEntity patientEntity = buildPatientEntity(actor, req);
        MedicalHistoryEntity savedEntity = patientMedicalHistoryRepo.save(patientEntity);
        return ResEither.value(savedEntity);
    }

    private MedicalHistoryEntity buildPatientEntity(CurrentStaff actor, MedicalHistoryReq req) {
        MedicalHistoryEntity entity = new MedicalHistoryEntity();

        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());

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


    public Optional<MedicalHistoryEntity> queryMedicalHistory(CurrentStaff staff, Long patientId) {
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
        Optional<MedicalHistoryEntity> dbRes = patientMedicalHistoryRepo.findByPatientId(patientId);

        return dbRes;
    }
}
