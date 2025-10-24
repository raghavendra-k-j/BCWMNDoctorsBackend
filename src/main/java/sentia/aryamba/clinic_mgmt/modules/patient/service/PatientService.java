package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientRequestDto;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;

@Slf4j
@Service
public class PatientService {
    @Autowired
    private PatientRepository patientRepository;

    public PatientResponseDto createPatient(PatientRequestDto request) {
        Patient patient = new Patient();
        log.debug("Creating the Patient");
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());

        Patient saved = patientRepository.save(patient);
       // log.info("Patient is created {}", saved.getId());
        return PatientResponseDto.fromEntity(saved);

    }
}
