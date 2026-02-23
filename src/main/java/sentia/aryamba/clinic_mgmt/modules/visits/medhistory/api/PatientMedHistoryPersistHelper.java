package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.PatientMedHistoryCreateDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.PatientMedHistoryDeleteDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.PatientMedHistoryUpdateChangesDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.PatientMedHistoryUpsertDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryPersistDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientMedHistoryPersistHelper {

    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final AuditHelperService auditHelperService;


    public Long createPatientMedHistory(
            Long medHistoryMasterId,
            String patientId,
            VisitCategory visitCategory,
            Long visitId,
            Long pregnancyEpisodeId,
            List<Long> selectedOptionIds,
            String textValue,
            String since,
            String notes,
            Boolean isRisk,
            String planOfManagement,
            Long staffId
    ) {
        // Build Entity
        PatientMedHistoryEntity entity = new PatientMedHistoryEntity();

        entity.setMedHistoryMasterId(medHistoryMasterId);
        entity.setPatientId(patientId);
        entity.setVisitCategory(visitCategory);
        entity.setVisitId(visitId);
        entity.setPregnancyEpisodeId(pregnancyEpisodeId);

        entity.setTextValue(textValue);

        entity.setSince(since);
        entity.setNotes(notes);
        entity.setIsRisk(isRisk);
        entity.setPlanOfManagement(planOfManagement);
        entity.setCreatedBy(staffId);
        entity.setUpdatedBy(staffId);

        // Persist Entity
        patientMedHistoryRepo.save(entity);

        if (!CollectionUtils.isEmpty(selectedOptionIds)) {
            List<PatientMedHistoryOptionEntity> optionEntities = new ArrayList<>();
            for (Long selectedOptionId : selectedOptionIds) {
                PatientMedHistoryOptionEntity optionEntity = new PatientMedHistoryOptionEntity();
                optionEntity.setMedHistoryMasterOptionId(selectedOptionId);
                optionEntity.setPatientMedHistoryId(entity.getPatientMedHistoryId());
                optionEntities.add(optionEntity);
            }
            patientMedHistoryOptionRepo.saveAll(optionEntities);
        }
    }


    /**
     * Helper method that saves the validated and built entities to the database.
     * This is used for efficient batch saving by grouping parent and child inserts.
     * Code Review: COMPLETED
     */
    private List<PatientMedHistoryPersistDto> createEntitiesInDatabase(@NotNull List<PatientMedHistoryPersistDto> dtos) {
        // Extract and save all parent entities to generate their IDs in the database
        List<PatientMedHistoryEntity> parents = dtos.stream()
                .map(PatientMedHistoryPersistDto::getEntity)
                .toList();

        // Batch insert parents
        patientMedHistoryRepo.saveAll(parents);
        patientMedHistoryRepo.flush();

        List<PatientMedHistoryOptionEntity> allChildrenToSave = new ArrayList<>();

        // Map the newly generated Parent IDs to their respective child option entities
        for (PatientMedHistoryPersistDto dto : dtos) {
            Long generatedParentId = dto.getEntity().getPatientMedHistoryId();
            if (!CollectionUtils.isEmpty(dto.getOptionEntities())) {
                for (PatientMedHistoryOptionEntity child : dto.getOptionEntities()) {
                    child.setPatientMedHistoryId(generatedParentId);
                    allChildrenToSave.add(child);
                }
            }
        }

        // Batch insert all child entities in a single secondary operation
        if (!allChildrenToSave.isEmpty()) {
            patientMedHistoryOptionRepo.saveAll(allChildrenToSave);
            patientMedHistoryOptionRepo.flush();
        }

        // Return the original DTOs, which now contain entities with all IDs assigned
        return dtos;
    }





    /**
     * Persists all the changes (creates, updates, deletes) for patient medical history and its options in the database.
     * The method processes everything in batches for efficiency
     * Code Review: COMPLETED
     */
    private void persistAll(PatientMedHistoryUpsertDto dto) {
        // Initialize lists to hold entities and audit info for batch processing
        List<PatientMedHistoryEntity> entitiesToSave = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToSave = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToDelete = new ArrayList<>();
        List<PatientMedHistoryEntity> entitiesToDelete = new ArrayList<>();
        List<AuditReq> auditReqs = new ArrayList<>();

        // Destructure the upsert DTO into separate lists for creates, updates, and deletes
        List<PatientMedHistoryCreateDto> createDtos = dto.createDtos();
        List<PatientMedHistoryUpdateChangesDto> updateChangesDtos = dto.updateChangesDtos();
        List<PatientMedHistoryDeleteDto> deleteDtos = dto.deleteDtos();

        // Process Create DTOs
        if (!CollectionUtils.isEmpty(createDtos)) {
            for (PatientMedHistoryCreateDto createDto : createDtos) {
                entitiesToSave.add(createDto.entity());
                optionsToSave.addAll(createDto.optionsToInsert());
            }
        }

        // Process Update DTOs
        if (!CollectionUtils.isEmpty(updateChangesDtos)) {
            for (PatientMedHistoryUpdateChangesDto updateChangesDto : updateChangesDtos) {
                entitiesToSave.add(updateChangesDto.entityToUpdate());
                optionsToSave.addAll(updateChangesDto.optionsToInsert());
                optionsToDelete.addAll(updateChangesDto.optionsToDelete());
                auditReqs.add(updateChangesDto.entityUpdateAuditReq());
                auditReqs.addAll(updateChangesDto.optionsDeleteAuditReqs());
            }
        }

        // Process Delete DTOs
        if (!CollectionUtils.isEmpty(deleteDtos)) {
            for (PatientMedHistoryDeleteDto deleteDto : deleteDtos) {
                entitiesToDelete.add(deleteDto.entityToDelete());
                optionsToDelete.addAll(deleteDto.optionsToDelete());
                auditReqs.add(deleteDto.entityDeleteAuditReq());
                auditReqs.addAll(deleteDto.optionsDeleteAuditReqs());
            }
        }

        // Delete child options first to avoid foreign key constraint violations
        if (!optionsToDelete.isEmpty()) {
            patientMedHistoryOptionRepo.deleteAll(optionsToDelete);
        }

        // Delete parent entities after child options are deleted
        if (!entitiesToDelete.isEmpty()) {
            patientMedHistoryRepo.deleteAll(entitiesToDelete);
        }

        // Save or update parent entities (this will handle both creates and updates)
        // Flush to generate IDs for new entities before saving options that reference those IDs
        List<PatientMedHistoryEntity> savedEntities = null;
        if (!entitiesToSave.isEmpty()) {
            savedEntities = patientMedHistoryRepo.saveAllAndFlush(entitiesToSave);
        }

        // Save or update child option entities (this will handle both creates and updates)
        // Options must be saved after parents to ensure foreign key references are valid
        if (!optionsToSave.isEmpty()) {
            assignIdToNewOptions(savedEntities, optionsToSave);
            patientMedHistoryOptionRepo.saveAll(optionsToSave);
        }

        // Audit
        if (!auditReqs.isEmpty()) {
            auditHelperService.doAuditBatch(auditReqs);
        }
    }

    /**
     * Assigns the correct database-generated parent IDs to the child option entities that were created in the same transaction.
     * This is necessary because when creating new parent entities, they do not have their database IDs until after they are saved.
     * Code Review: COMPLETED
     */
    private void assignIdToNewOptions(List<PatientMedHistoryEntity> savedEntities, List<PatientMedHistoryOptionEntity> optionsToSave) {
        if (CollectionUtils.isEmpty(savedEntities) || CollectionUtils.isEmpty(optionsToSave)) {
            return;
        }

        // Map tempId to the saved Entity to quickly find the new database-generated ID
        Map<String, PatientMedHistoryEntity> tempIdToEntityMap = savedEntities.stream()
                .filter(entity -> entity.getTempId() != null)
                .collect(Collectors.toMap(PatientMedHistoryEntity::getTempId, entity -> entity));

        // Iterate through options to link them to their saved parent entities
        for (PatientMedHistoryOptionEntity option : optionsToSave) {
            // Skip if the ID is already assigned (e.g., updates or pre-linked entities)
            if (option.getPatientMedHistoryId() != null) {
                continue;
            }

            String tempParentId = option.getTempParentId();

            // Ensure the option actually has a temporary ID reference to work with
            if (tempParentId == null) {
                continue;
            }

            PatientMedHistoryEntity parentEntity = tempIdToEntityMap.get(tempParentId);

            // Throw an exception only if the mapping is missing
            if (parentEntity == null) {
                throw new IllegalStateException("No matching parent entity found for tempParentId: " + tempParentId);
            }

            // Assign the real database ID generated for the parent to the child option
            option.setPatientMedHistoryId(parentEntity.getPatientMedHistoryId());
        }
    }


    /**
     * Helper method to update the value-based fields of a PatientMedHistoryEntity.
     * This is used to centralize the logic for updating these fields during an update operation.
     * Code Review: COMPLETED
     */
    private void updateValueBasedFields(PatientMedHistoryEntity entity, String since, String notes, Boolean isRisk,
                                        String planOfManagement) {
        entity.setSince(since);
        entity.setNotes(notes);
        entity.setIsRisk(isRisk);
        entity.setPlanOfManagement(planOfManagement);
    }




}
