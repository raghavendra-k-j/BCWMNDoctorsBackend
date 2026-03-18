package sentia.aryamba.clinic_mgmt.modules.patientstatus.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.repo.PatientStatusRepo;

@Service
@RequiredArgsConstructor
public class PatientRiskService {

    private final PatientStatusRepo patientStatusRepository;

    public void markPatientRisk(String patientId, Long userId, Integer pregnancyNumber,String status) {

        PatientStatusEntity patientStatusEntity = patientStatusRepository.findTopByPatientId(patientId);

        if(patientStatusEntity == null) {
            PatientStatusEntity entity = PatientStatusEntity.builder()
                    .patientId(patientId)
                    .status(status)
                    .pregnancyNumber(pregnancyNumber)
                    .hasRiks(true)
                    .createdBy(userId)
                    .updatedBy(userId)
                    .build();

            patientStatusRepository.save(entity);
        }
    }
}