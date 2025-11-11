package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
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
    private final PatientDetailsService patientDetailsService;
    private final StaffAccessService staffAccessService;

    @Transactional
    public PatientDetails createPatient(CurrentStaff actor, CreatePatientReq req) {
        staffAccessService.ensureAuthorized(actor);
        if (req == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        PatientEntity entity = new PatientEntity();
        entity.setFacilityId(actor.getFacilityId());
        entity.setBranchId(actor.getBranchId());
        entity.setHospitalNo(req.getHospitalNo());
        entity.setName(req.getName());
        entity.setDob(req.getDob());
        entity.setAge(DateFns.years(entity.getDob()));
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
        entity.setCreatedBy(actor.getId());
        entity.setUpdatedBy(actor.getId());
        PatientEntity saved = patientRepo.save(entity);
        return patientDetailsService.getPatientDetailsById(actor, saved.getPatientId());
    }
}