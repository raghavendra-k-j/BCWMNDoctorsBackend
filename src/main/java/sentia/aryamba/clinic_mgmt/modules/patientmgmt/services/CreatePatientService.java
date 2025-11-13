package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CreatePatientReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class CreatePatientService {

    private final PatientRepo patientRepo;
    private final PatientDetailHelper patientDetailHelper;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;

    @Transactional
    public PatientDetails createPatient(CurrentStaff actor, CreatePatientReq req) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(req, "CreatePatientReq cannot be null");

        ResEither<HttpError, PatientEntity> resEither = doCreatePatient(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MPatientMgmt.create_patient_failed_title), resEither.getError());
        }

        var patient = resEither.getValue();
        return patientDetailHelper.buildPatientDetailsFromId(patient.getPatientId());
    }

    private ResEither<HttpError, PatientEntity> doCreatePatient(CurrentStaff actor, CreatePatientReq req) {
        // TODO: Validate req fields, once confirmed by the team

        // Check for hospital no conflict
        boolean existsByHospitalNo = patientRepo.existsByFacilityIdAndBranchIdAndHospitalNo(actor.getFacilityId(), actor.getBranchId(), req.getHospitalNo());
        if (existsByHospitalNo) {
            var error = HttpError.conflict(ms.get(MPatientMgmt.upsert_patient_hospital_no_conflict_details));
            return ResEither.error(error);
        }

        // Create patient
        PatientEntity patientEntity = buildPatientEntity(actor, req);
        PatientEntity savedEntity = patientRepo.save(patientEntity);
        return ResEither.value(savedEntity);
    }

    private PatientEntity buildPatientEntity(CurrentStaff actor, CreatePatientReq req) {
        PatientEntity entity = new PatientEntity();

        entity.setFacilityId(actor.getFacilityId());
        entity.setBranchId(actor.getBranchId());
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());

        entity.setHospitalNo(req.getHospitalNo());
        entity.setName(req.getName());
        entity.setDob(req.getDob());
        entity.setAge(DateFns.years(req.getDob()));
        entity.setPhone(req.getPhone());
        entity.setEmail(req.getEmail());
        entity.setWhatsappNumber(req.getWhatsappNumber());
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLine2(req.getAddressLine2());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setCountry(req.getCountry());
        entity.setEmergencyContactName(req.getEmergencyContactName());
        entity.setEmergencyContactRelationship(req.getEmergencyContactRelationship());
        entity.setEmergencyContactPhone(req.getEmergencyContactPhone());

        return entity;
    }
}