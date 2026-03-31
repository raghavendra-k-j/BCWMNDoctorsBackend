package sentia.aryamba.clinic_mgmt.modules.patientstatus.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.repo.PatientStatusRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientRiskService {

    private final PatientStatusRepo patientStatusRepository;
    private final PatientRepo patientRepo;
    private final AuditHelperService auditHelperService;


    public void markPatientRisk(String patientId, Long userId, Integer pregnancyNumber, String status, CurrentActor actor) {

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


            PatientEntity patientEntity = patientRepo.findByPatientIdAndIsActiveTrue(patientId);
            PatientEntity oldPatientEntity = patientEntity.clone();

            patientEntity.setHasRisks(true);
            patientEntity.setUpdatedAt(LocalDateTime.now());
            patientEntity.setUpdatedBy(userId.toString());

            patientRepo.save(patientEntity);

            if (userId != null) {
                auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
            }
        }

    }
}