package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditActions;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Responsible for handling the persistence of patient medical history records.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class PatientMedHistoryPersistHelper {

    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final AuditHelperService auditHelperService;
    private final MedHistoryQueryHelper medHistoryQueryHelper;


    /**
     * Main entry point for upserting patient medical history records.
     * Handles batch operations for create, update, and delete with proper auditing.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void upsert(@NotNull @Valid PatientMedHistoryUpsertReq req) {
        // Fetch existing entities from the database in this context
        var existingPatientMedHistoryDto = medHistoryQueryHelper.getPatientMedHistoryInVisitCategoryContext(
                req.getPatientId(), req.getVisitCategory(), req.getPregnancyEpisodeId(), req.getVisitId());

        // Fetch all related master DTOs for both existing entities and incoming request items
        List<MedHistoryMasterDto> medHistoryMasterDtos = fetchMasterDtoForReq(req, existingPatientMedHistoryDto);

        // Build lookup maps for efficient access
        Map<Long, PatientMedHistoryDto> existingByMasterId = existingPatientMedHistoryDto.stream()
                .collect(Collectors.toMap(dto -> dto.entity().getMedHistoryMasterId(), dto -> dto));

        Map<Long, MedHistoryMasterDto> masterByMasterId = medHistoryMasterDtos.stream()
                .collect(Collectors.toMap(dto -> dto.entity().getMedHistoryMasterId(), dto -> dto));

        // 4. Initialize result collections for batch processing
        List<PatientMedHistoryCreateDto> createDtos = new ArrayList<>();
        List<PatientMedHistoryUpdateChangesDto> updateChangesDtos = new ArrayList<>();
        List<PatientMedHistoryDeleteDto> deleteDtos = new ArrayList<>();

        // 5. Process each request item
        if (!CollectionUtils.isEmpty(req.getItems())) {
            for (PatientMedHistoryUpsertReq.Item item : req.getItems()) {
                processItem(item, masterByMasterId, existingByMasterId,
                        createDtos, updateChangesDtos, deleteDtos, req);
            }
        }

        // 6. Build the upsert DTO and persist all changes in batch
        PatientMedHistoryUpsertDto upsertDto = new PatientMedHistoryUpsertDto(
                createDtos, updateChangesDtos, deleteDtos);

        persistAll(upsertDto);
    }


    /**
     * Fetches all the related master DTOs for the given upsert request and existing patient medical history entities.
     * This method collects all unique master IDs from both the request items and existing entities, and
     * fetches the corresponding master DTOs in a single query to avoid N+1 query issues.
     * Code Review: COMPLETED
     */
    private List<MedHistoryMasterDto> fetchMasterDtoForReq(
            PatientMedHistoryUpsertReq req,
            List<PatientMedHistoryDto> existingPatientMedHistoryDto
    ) {
        // Fetch all related master dto
        Set<Long> masterIds = new HashSet<>();
        if (!CollectionUtils.isEmpty(req.getItems())) {
            for (PatientMedHistoryUpsertReq.Item item : req.getItems()) {
                masterIds.add(item.getMedHistoryMasterId());
            }
        }
        if (!CollectionUtils.isEmpty(existingPatientMedHistoryDto)) {
            for (PatientMedHistoryDto dto : existingPatientMedHistoryDto) {
                masterIds.add(dto.entity().getMedHistoryMasterId());
            }
        }

        // Fetch all related master dtos in a single query to avoid N+1 issues
        return medHistoryQueryHelper.getMedHistoryMasterDtosIn(req.getFacilityId(),
                masterIds.stream().toList(), req.getCategory());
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
        // If there are no saved parent entities or no options to save, there's nothing to assign, so we can return early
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

    // ==================== NEW HELPER METHODS FOR UPSERT ====================

    /**
     * Routes each request item to the appropriate handler based on the operation type.
     * Determines if the item should be created, updated, or deleted.
     * Code Review: COMPLETED
     */
    private void processItem(
            PatientMedHistoryUpsertReq.Item item,
            Map<Long, MedHistoryMasterDto> masterByMasterId,
            Map<Long, PatientMedHistoryDto> existingByMasterId,
            List<PatientMedHistoryCreateDto> createDtos,
            List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
            List<PatientMedHistoryDeleteDto> deleteDtos,
            PatientMedHistoryUpsertReq req
    ) {
        MedHistoryMasterDto masterDto = masterByMasterId.get(item.getMedHistoryMasterId());
        if (masterDto == null) {
            return; // Skip if master not found
        }

        MedHistoryInputType inputType = masterDto.entity().getInputType();
        boolean isEmptyValue = isValueEmpty(inputType, item);

        if (isEmptyValue && item.getPatientMedHistoryId() != null) {
            // DELETE operation - only if entity exists
            handleDelete(item, existingByMasterId, deleteDtos, req.getActorId());
        } else if (!isEmptyValue && item.getPatientMedHistoryId() == null) {
            // CREATE operation
            handleCreate(item, masterDto, createDtos, req);
        } else if (!isEmptyValue) {
            // UPDATE operation
            handleUpdate(item, masterDto, existingByMasterId, updateChangesDtos, req);
        }
        // If empty and no existing ID, nothing to do
    }

    /**
     * Determines if the item has an empty value based on its input type.
     * For FREE_TEXT: checks if textValue is null or blank.
     * For SELECT types: checks if selectedOptionIds is null or empty.
     * Code Review: COMPLETED
     */
    private boolean isValueEmpty(MedHistoryInputType inputType, PatientMedHistoryUpsertReq.Item item) {
        if (inputType == MedHistoryInputType.FREE_TEXT) {
            return StringUtils.isBlank(item.getTextValue());
        }
        // SINGLE_SELECT or MULTI_SELECT
        return CollectionUtils.isEmpty(item.getSelectedOptionIds());
    }

    /**
     * Handles creation of a new patient medical history entity with its options.
     * Uses tempId for linking parent-child before persistence.
     * Validates that all selected option IDs belong to the master.
     * Code Review: COMPLETED
     */
    private void handleCreate(
            PatientMedHistoryUpsertReq.Item item,
            MedHistoryMasterDto masterDto,
            List<PatientMedHistoryCreateDto> createDtos,
            PatientMedHistoryUpsertReq req
    ) {
        // Generate temp ID for parent-child linking
        String tempId = UUID.randomUUID().toString();

        // Build the entity
        PatientMedHistoryEntity entity = new PatientMedHistoryEntity();
        entity.setTempId(tempId);
        entity.setMedHistoryMasterId(item.getMedHistoryMasterId());
        entity.setPatientId(req.getPatientId());
        entity.setVisitCategory(req.getVisitCategory());
        entity.setVisitId(req.getVisitId());
        entity.setPregnancyEpisodeId(req.getPregnancyEpisodeId());
        entity.setTextValue(item.getTextValue());
        entity.setCreatedBy(req.getActorId());
        entity.setUpdatedBy(req.getActorId());

        // Set value-based fields
        updateValueBasedFields(entity, item.getSince(), item.getNotes(),
                item.getIsRisk(), item.getPlanOfManagement());

        // Build options for SELECT types with validation
        List<PatientMedHistoryOptionEntity> optionsToInsert = new ArrayList<>();
        if (masterDto.entity().getInputType() != MedHistoryInputType.FREE_TEXT
                && !CollectionUtils.isEmpty(item.getSelectedOptionIds())) {
            // Validate that all selected options belong to this master
            validateSelectedOptions(item.getSelectedOptionIds(), masterDto.options());

            for (Long optionId : item.getSelectedOptionIds()) {
                PatientMedHistoryOptionEntity option = new PatientMedHistoryOptionEntity();
                option.setMedHistoryMasterOptionId(optionId);
                option.setTempParentId(tempId);
                optionsToInsert.add(option);
            }
        }

        createDtos.add(new PatientMedHistoryCreateDto(entity, optionsToInsert));
    }

    /**
     * Handles update of an existing patient medical history entity.
     * Clones old entity for audit, updates fields, and determines option changes.
     * Validates that the patientMedHistoryId in the request matches the looked-up entity.
     * Code Review: COMPLETED
     */
    private void handleUpdate(
            PatientMedHistoryUpsertReq.Item item,
            MedHistoryMasterDto masterDto,
            Map<Long, PatientMedHistoryDto> existingByMasterId,
            List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
            PatientMedHistoryUpsertReq req
    ) {
        PatientMedHistoryDto existingDto = existingByMasterId.get(item.getMedHistoryMasterId());
        if (existingDto == null) {
            return; // Nothing to update
        }

        PatientMedHistoryEntity entity = existingDto.entity();

        // Validate that the provided patientMedHistoryId matches the looked-up entity
        if (item.getPatientMedHistoryId() != null
                && !item.getPatientMedHistoryId().equals(entity.getPatientMedHistoryId())) {
            throw new IllegalStateException(
                    "patientMedHistoryId mismatch: provided " + item.getPatientMedHistoryId()
                            + " but found " + entity.getPatientMedHistoryId()
                            + " for medHistoryMasterId " + item.getMedHistoryMasterId());
        }

        // Clone old entity for audit comparison
        PatientMedHistoryEntity oldEntity = entity.clone();

        // Update entity fields
        entity.setTextValue(item.getTextValue());
        entity.setUpdatedBy(req.getActorId());
        updateValueBasedFields(entity, item.getSince(), item.getNotes(),
                item.getIsRisk(), item.getPlanOfManagement());

        // Prepare audit for entity update
        AuditReq entityUpdateAuditReq = auditHelperService.prepareAuditUpdates(
                entity, oldEntity, UserType.STAFF, String.valueOf(req.getActorId()));

        // Handle option changes for SELECT types
        List<PatientMedHistoryOptionEntity> optionsToDelete = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToInsert = new ArrayList<>();

        if (masterDto.entity().getInputType() != MedHistoryInputType.FREE_TEXT) {
            processOptionChanges(
                    existingDto.options(),
                    item.getSelectedOptionIds(),
                    masterDto.options(),
                    entity.getPatientMedHistoryId(),
                    optionsToDelete,
                    optionsToInsert
            );
        }

        updateChangesDtos.add(new PatientMedHistoryUpdateChangesDto(
                entity,
                entityUpdateAuditReq,
                optionsToDelete,
                List.of(), // Options don't have individual audit
                optionsToInsert
        ));
    }

    /**
     * Handles deletion of an existing patient medical history entity and its options.
     * Prepares entities and audit requests for batch deletion.
     * Validates that the patientMedHistoryId in the request matches the looked-up entity.
     * Code Review: COMPLETED
     */
    private void handleDelete(
            PatientMedHistoryUpsertReq.Item item,
            Map<Long, PatientMedHistoryDto> existingByMasterId,
            List<PatientMedHistoryDeleteDto> deleteDtos,
            Long actorId
    ) {
        PatientMedHistoryDto existingDto = existingByMasterId.get(item.getMedHistoryMasterId());
        if (existingDto == null) {
            return; // Nothing to delete
        }

        PatientMedHistoryEntity entityToDelete = existingDto.entity();

        // Validate that the provided patientMedHistoryId matches the looked-up entity
        if (item.getPatientMedHistoryId() != null
                && !item.getPatientMedHistoryId().equals(entityToDelete.getPatientMedHistoryId())) {
            throw new IllegalStateException(
                    "patientMedHistoryId mismatch: provided " + item.getPatientMedHistoryId()
                            + " but found " + entityToDelete.getPatientMedHistoryId()
                            + " for medHistoryMasterId " + item.getMedHistoryMasterId());
        }

        List<PatientMedHistoryOptionEntity> optionsToDelete = existingDto.options();

        // Prepare audit for entity deletion using AuditHelperService for consistency
        AuditReq entityDeleteAuditReq = prepareDeleteAuditReq(entityToDelete, actorId);

        deleteDtos.add(new PatientMedHistoryDeleteDto(
                entityToDelete,
                entityDeleteAuditReq,
                optionsToDelete,
                List.of() // Options don't have individual audit
        ));
    }

    /**
     * Determines which options to add and remove for SELECT types during update.
     * Compares existing options with new selection and calculates differences.
     * Validates that all selected option IDs belong to the master.
     * Code Review: COMPLETED
     */
    private void processOptionChanges(
            List<PatientMedHistoryOptionEntity> existingOptions,
            List<Long> newSelectedOptionIds,
            List<MedHistoryMasterOptionEntity> validMasterOptions,
            Long patientMedHistoryId,
            List<PatientMedHistoryOptionEntity> optionsToDelete,
            List<PatientMedHistoryOptionEntity> optionsToInsert
    ) {
        // Build set of valid option IDs for efficient validation
        Set<Long> validOptionIds = validMasterOptions.stream()
                .map(MedHistoryMasterOptionEntity::getMedHistoryMasterOptionId)
                .collect(Collectors.toSet());

        // Get existing option IDs
        Set<Long> existingOptionIds = existingOptions.stream()
                .map(PatientMedHistoryOptionEntity::getMedHistoryMasterOptionId)
                .collect(Collectors.toSet());

        Set<Long> newOptionIds = newSelectedOptionIds != null
                ? new HashSet<>(newSelectedOptionIds)
                : Set.of();

        // Validate that all new option IDs are valid (belong to this master)
        for (Long newOptionId : newOptionIds) {
            if (!validOptionIds.contains(newOptionId)) {
                throw new IllegalArgumentException(
                        "Invalid option ID " + newOptionId + " does not belong to this medical history master");
            }
        }

        // Find options to delete (exist in DB but not in new selection)
        for (PatientMedHistoryOptionEntity existingOption : existingOptions) {
            if (!newOptionIds.contains(existingOption.getMedHistoryMasterOptionId())) {
                optionsToDelete.add(existingOption);
            }
        }

        // Find options to insert (in new selection but not in DB)
        for (Long newOptionId : newOptionIds) {
            if (!existingOptionIds.contains(newOptionId)) {
                PatientMedHistoryOptionEntity newOption = new PatientMedHistoryOptionEntity();
                newOption.setMedHistoryMasterOptionId(newOptionId);
                newOption.setPatientMedHistoryId(patientMedHistoryId);
                optionsToInsert.add(newOption);
            }
        }
    }

    /**
     * Validates that all selected option IDs belong to the given master.
     * This prevents invalid option references from being inserted.
     * Code Review: COMPLETED
     */
    private void validateSelectedOptions(
            List<Long> selectedOptionIds,
            List<MedHistoryMasterOptionEntity> validMasterOptions
    ) {
        if (CollectionUtils.isEmpty(selectedOptionIds)) {
            return;
        }

        Set<Long> validOptionIds = validMasterOptions.stream()
                .map(MedHistoryMasterOptionEntity::getMedHistoryMasterOptionId)
                .collect(Collectors.toSet());

        for (Long optionId : selectedOptionIds) {
            if (!validOptionIds.contains(optionId)) {
                throw new IllegalArgumentException(
                        "Invalid option ID " + optionId + " does not belong to this medical history master");
            }
        }
    }

    /**
     * Prepares audit request for entity deletion using AuditHelperService pattern.
     * Code Review: COMPLETED
     */
    private AuditReq prepareDeleteAuditReq(PatientMedHistoryEntity entity, Long actorId) {
        List<AuditValue> deleteData = entity.getDeleteAuditData();
        if (CollectionUtils.isEmpty(deleteData)) {
            return null;
        }

        AuditReq req = new AuditReq();
        req.setUserType(UserType.STAFF);
        req.setUserName(String.valueOf(actorId));
        req.setAction(AuditActions.DELETE);
        req.setTableName(entity.getTableName());
        req.setRecordId(entity.getAuditRecordId());
        req.setChanges(deleteData);
        return req;
    }


}
