package sentia.aryamba.clinic_mgmt.modules.patient.service.interfaces;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientRequestDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;

public interface PatientService {
    Page<Patient> searchFacilities(PatientRequestDto request);

}
