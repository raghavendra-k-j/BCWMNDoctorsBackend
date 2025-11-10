package sentia.aryamba.clinic_mgmt.modules.patient.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;


public interface PatientCURDService {

    Patient createPatient(Patient patient);
    Page<Patient> getAllPatients(Pageable pageable, String search);

    Patient updateIfDeleted(String womanId, String inactivatedReason);

    Patient getPatientById(Long autoId);
}
