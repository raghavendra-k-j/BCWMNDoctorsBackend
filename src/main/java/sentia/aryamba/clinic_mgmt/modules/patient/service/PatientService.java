package sentia.aryamba.clinic_mgmt.modules.patient.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientRequestDto;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;

@Service
public class PatientService {
    @Autowired
    private PatientRepository patientRepository;

    public PatientResponseDto createPatient(PatientRequestDto request) {
        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());

        Patient saved = patientRepository.save(patient);

        return PatientResponseDto.fromEntity(saved);
    }
}
