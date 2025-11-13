/*
package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityCRUDService;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientRequestDto;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.exception.PatientException;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;
import sentia.aryamba.clinic_mgmt.modules.patient.service.interfaces.PatientCURDService;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

@Slf4j
@Service
public class PatientServiceImpl implements PatientCURDService {
    @Autowired
    private PatientRepository patientRepository;

    @Override
    public Patient createPatient(Patient facility) {
//        return null;
        return patientRepository.save(facility);
    }

    @Override
    public Page<Patient> getAllPatients(Pageable pageable, String search) {

        if (search != null && !search.isBlank()) {
            return patientRepository.findByWomanNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhonePrimaryContainingIgnoreCase(
                    search, search,search, pageable);
        } else {
            return patientRepository.findAll(pageable);
        }
    }

    @Override
    public Patient updateIfDeleted(String womanId, String inactivatedReason) {
        Patient existing = (Patient) patientRepository.findByWomanId(womanId)
                .orElseThrow(() -> new PatientException(""+womanId));

        existing.setWomanIsactive(0);
        existing.setInactivatedReason(inactivatedReason);
        return patientRepository.save(existing);
    }

    @Override
    public Patient getPatientById(Long autoId) {
        return patientRepository.findById(autoId)
                .orElseThrow(() -> new FacilityNotFoundException(Math.toIntExact(autoId)));
//        return patientRepository.findById(autoId);
    }




   */
/* public PatientResponseDto createPatient(PatientRequestDto request) {
        Patient patient = new Patient();
        log.debug("Creating the Patient");
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());

        Patient saved = patientRepository.save(patient);
       // log.info("Patient is created {}", saved.getId());
        return PatientResponseDto.fromEntity(saved);

    }*//*

}
*/
