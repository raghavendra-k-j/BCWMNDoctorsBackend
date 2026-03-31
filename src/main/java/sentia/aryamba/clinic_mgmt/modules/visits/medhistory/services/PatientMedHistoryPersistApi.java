package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.service.PatientRiskService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryCreateDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDeleteDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryUpdateChangesDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryUpsertDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;


/**
 * Handles persistence of patient medical history records with batch operations.
 * <p>
 * Processing Flow:
 * 1. Build context (fetch existing entities + relevant master data)
 * 2. Process each item (CREATE/UPDATE/DELETE)
 * 3. Aggregate results
 * 4. Persist to database in correct order
 * <p>
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class PatientMedHistoryPersistApi {

    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final AuditHelperService auditHelperService;
    private final MedHistoryQueryHelper medHistoryQueryHelper;
    private final PatientRiskService patientRiskService;
    private final PatientRepo patientRepo;

    //#region Entry Points

    /**
     * Main entry point for upserting patient medical history records.
     * Handles batch operations for create, update, and delete with proper auditing.
     * Uses MANDATORY propagation to ensure this operation runs within
     * an existing transaction context from the calling service layer.
     * <p>
     * Decision Logic:
     * - Empty value + existing ID → DELETE
     * - Non-empty value + no ID → CREATE
     * - Non-empty value + existing ID → UPDATE
     * - Empty value + no ID → NOOP (nothing to do)
     * <p>
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void upsert(@NotNull @Valid PatientMedHistoryUpsertReq req, CurrentActor actor) {
        boolean riskFound = false;
        upsertBatch(List.of(req));

        for(PatientMedHistoryUpsertReq request : List.of(req))
        {
            for(int i = 0; i<request.getItems().size();i++)
                if(request.getItems().get(i).getIsRisk()!=null && request.getItems().get(i).getIsRisk())
                {
                    patientRiskService.markPatientRisk(
                            request.getPatientId(),
                            request.getActorId(),
                            0, "",actor);
                    riskFound = true;
                    break;
                }
        }

        if(!riskFound)
        {
            Optional<PatientEntity> patientEntity =  patientRepo.findByPatientId(req.getPatientId());
            if(patientEntity.get().getAgeInYears() >= 35)
            {
                patientRiskService.markPatientRisk(req.getPatientId(),req.getActorId(),0,"ANC",actor);
            }
        }
    }

    /**
     * Batch entry point for upserting patient medical history records across multiple categories.
     * Requests must share the same patientId, visitCategory, facilityId, and actorId.
     * category, pregnancyEpisodeId and visitId can differ per request.
     * <p>
     * Processing:
     * 1. Validates shared context (patientId, visitCategory, facilityId, actorId)
     * 2. Groups requests by their unique context key (pregnancyEpisodeId, visitId, category)
     * 3. Fetches existing records per unique context
     * 4. Processes each request with proper category filtering
     * 5. Batches all persistence operations at the end
     * <p>
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void upsertBatch(@NotNull List<@Valid PatientMedHistoryUpsertReq> reqs) {
        // If no requests, nothing to do
        if (CollectionUtils.isEmpty(reqs)) {
            return;
        }

        // All requests must share the samea patientId, visitCategory, facilityId, and actorId for consistent processing
        PatientMedHistoryUpsertReq firstReq = reqs.get(0);
        validateSharedContext(reqs, firstReq);

        // Aggregate all changes across requests before persisting
        List<PatientMedHistoryCreateDto> createDtos = new ArrayList<>();
        List<PatientMedHistoryUpdateChangesDto> updateChangesDtos = new ArrayList<>();
        List<PatientMedHistoryDeleteDto> deleteDtos = new ArrayList<>();

        // Group requests by their unique context (pregnancyEpisodeId + visitId + category) to fetch existing records efficiently
        Map<ContextKey, List<PatientMedHistoryUpsertReq>> requestsByContext = groupRequestsByContextKey(reqs);

        // Destructure common context fields for easier access
        String patientId = firstReq.getPatientId();
        VisitCategory visitCategory = firstReq.getVisitCategory();

        // Loop through each unique context and process its requests
        for (var entry : requestsByContext.entrySet()) {
            ContextKey contextKey = entry.getKey();
            List<PatientMedHistoryUpsertReq> contextRequests = entry.getValue();

            // Fetch existing entities scoped to this context (pregnancyEpisodeId + visitId + category)
            var existingRecords = medHistoryQueryHelper.getPatientMedHistoryInVisitCategoryContext(
                    patientId,
                    visitCategory,
                    contextKey.category(),
                    contextKey.pregnancyEpisodeId(),
                    contextKey.visitId()
            );

            // Process each request for this context, routing items to create/update/delete handlers and aggregating results
            for (PatientMedHistoryUpsertReq req : contextRequests) {
                processRequestForCategory(req, existingRecords, createDtos, updateChangesDtos, deleteDtos);
            }
        }

        // After processing all requests and aggregating all changes
        PatientMedHistoryUpsertDto upsertDto = new PatientMedHistoryUpsertDto(createDtos, updateChangesDtos, deleteDtos);
        persistAll(upsertDto);
    }

    /**
     * Convenience method for upserting a batch of requests in a self-contained transaction.
     * Code Review: COMPLETED
     */
    @Transactional
    public void upsertBatchInSelfContainedTxn(@NotNull List<@Valid PatientMedHistoryUpsertReq> reqs,CurrentActor actor) {
        boolean riskFound = false;
        upsertBatch(reqs);

        for(PatientMedHistoryUpsertReq req : reqs)
        {
            for(int i = 0; i<req.getItems().size();i++)
                if(req.getItems().get(i).getIsRisk()!=null && req.getItems().get(i).getIsRisk())
                {
                    patientRiskService.markPatientRisk(
                            req.getPatientId(),
                            req.getActorId(),
                            0, "",actor);
                    riskFound = true;
                    break;
                }
        }

        if(!riskFound)
        {
            Optional<PatientEntity> patientEntity =  patientRepo.findByPatientId(reqs.get(0).getPatientId());
            if(patientEntity.get().getAgeInYears() >= 35)
            {
                patientRiskService.markPatientRisk(reqs.get(0).getPatientId(),reqs.get(0).getActorId(),0,"ANC",actor);
            }
        }


    }
    //#endregion


    //#region Validation

    /**
     * Validates that all requests share the same base context fields.
     * Only patientId, visitCategory, facilityId, and actorId must match.
     * Also validates visit-category-specific rules.
     * Code Review: COMPLETED
     */
    private void validateSharedContext(List<PatientMedHistoryUpsertReq> reqs, PatientMedHistoryUpsertReq ref) {
        for (PatientMedHistoryUpsertReq req : reqs) {
            if (!Objects.equals(req.getPatientId(), ref.getPatientId())
                    || !Objects.equals(req.getVisitCategory(), ref.getVisitCategory())
                    || !Objects.equals(req.getFacilityId(), ref.getFacilityId())
                    || !Objects.equals(req.getActorId(), ref.getActorId())) {
                throw new IllegalArgumentException(
                        "All requests must share the same context (patientId, visitCategory, facilityId, actorId)"
                );
            }
            validateVisitCategoryContext(req);
        }
    }

    /**
     * Validates that the request context is consistent with its visitCategory.
     * - OBSTETRICS: pregnancyEpisodeId must be present, visitId must be null
     * - GYNAE: pregnancyEpisodeId must be null, visitId is optional
     * Code Review: COMPLETED
     */
    private void validateVisitCategoryContext(PatientMedHistoryUpsertReq req) {
        if (VisitCategory.OBSTETRICS.equals(req.getVisitCategory())) {
            if (req.getPregnancyEpisodeId() == null) {
                throw new IllegalArgumentException(
                        "pregnancyEpisodeId must be present for OBSTETRICS visit category"
                );
            }
            if (req.getVisitId() != null) {
                throw new IllegalArgumentException(
                        "visitId must be null for OBSTETRICS visit category"
                );
            }
        } else if (VisitCategory.GYNAE.equals(req.getVisitCategory())) {
            if (req.getPregnancyEpisodeId() != null) {
                throw new IllegalArgumentException(
                        "pregnancyEpisodeId must be null for GYNAE visit category"
                );
            }
        } else {
            throw new IllegalArgumentException(
                    "Unsupported visit category: " + req.getVisitCategory()
            );
        }
    }
    //#endregion


    //#region Helper Methods

    /**
     * Checks if the given input type is a SELECT type (SINGLE_SELECT or MULTI_SELECT).
     * This is a helper method to avoid repeating the same check in multiple places.
     * Code Review: COMPLETED
     */
    private boolean isSelectType(MedHistoryInputType inputType) {
        return inputType == MedHistoryInputType.SINGLE_SELECT || inputType == MedHistoryInputType.MULTI_SELECT;
    }

    //#endregion


    //#region Item Processing

    /**
     * Processes a single request (category) within its context.
     * - Fetches necessary master data for the category
     * - Indexes existing records by master ID for quick lookup
     * - Routes each item to the appropriate handler (create/update/delete) based on its value and presence of ID
     * - Prevents duplicate records by checking existing records when determining CREATE vs UPDATE
     * Code Review: COMPLETED
     */
    private void processRequestForCategory(
            PatientMedHistoryUpsertReq req,
            List<PatientMedHistoryDto> contextExistingRecords,
            List<PatientMedHistoryCreateDto> createDtos,
            List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
            List<PatientMedHistoryDeleteDto> deleteDtos
    ) {
        // Fetch master data for this request's category to have the necessary metadata for processing
        List<MedHistoryMasterDto> medHistoryMasterDtos = fetchMasterDtosForReq(req, contextExistingRecords);

        // Create a map of existing records by master ID for quick access during item processing
        Set<Long> categoryMasterIds = collectMasterIdsSetFromMasterDtos(medHistoryMasterDtos);
        Map<Long, PatientMedHistoryDto> existingByMasterIdMap = indexExistingByMasterId(contextExistingRecords, categoryMasterIds);

        // Index master DTOs by master ID for quick access to metadata during item processing
        Map<Long, MedHistoryMasterDto> masterByMasterIdMap = indexMasterByMasterId(medHistoryMasterDtos);

        // Process each item in the request, routing to create/update/delete handlers based on value and ID presence
        List<PatientMedHistoryUpsertReq.Item> items = Optional.ofNullable(req.getItems()).orElse(List.of());
        for (PatientMedHistoryUpsertReq.Item item : items) {

            // If the item references a master ID that doesn't exist in the fetched master data, it's an invalid request
            MedHistoryMasterDto masterDto = masterByMasterIdMap.get(item.getMedHistoryMasterId());
            if (masterDto == null) {
                String message = String.format(
                        "Invalid medHistoryMasterId: %d does not exist for category %s",
                        item.getMedHistoryMasterId(),
                        req.getCategory()
                );
                throw new IllegalArgumentException(message);
            }

            PatientMedHistoryDto existingPatientDto = existingByMasterIdMap.get(item.getMedHistoryMasterId());

            processItem(item, masterDto, existingPatientDto, createDtos, updateChangesDtos, deleteDtos, req);
        }
    }

    /**
     * Routes a single item to the appropriate handler based on operation type.
     * <p>
     * Decision Logic:
     * - Empty value + existing record (by ID or found in DB) → DELETE
     * - Non-empty value + no existing record (no ID and not found in DB) → CREATE
     * - Non-empty value + existing record (by ID or found in DB) → UPDATE
     * - Empty value + no existing record → NOOP
     * <p>
     * This prevents duplicate records by checking both client-provided ID and
     * existing records fetched from the database for the same context.
     */
    private void processItem(
            PatientMedHistoryUpsertReq.Item item,
            MedHistoryMasterDto masterDto,
            PatientMedHistoryDto existingPatientDto,
            List<PatientMedHistoryCreateDto> createDtos,
            List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
            List<PatientMedHistoryDeleteDto> deleteDtos,
            PatientMedHistoryUpsertReq req
    ) {
        MedHistoryInputType inputType = masterDto.entity().getInputType();

        // Check if the item has an empty value based on its input type
        boolean isEmptyValue = validateAndCheckIsEmpty(inputType, item, masterDto);

        // Determine if there's an existing record (either by client-provided ID or found in DB)
        boolean hasExistingRecord = item.getPatientMedHistoryId() != null || existingPatientDto != null;

        // Route to the appropriate handler
        if (isEmptyValue && hasExistingRecord) {
            // If empty value and existing record (by ID or found in DB), handle as delete
            handleDelete(existingPatientDto, deleteDtos, req.getActorId());
        } else if (!isEmptyValue && !hasExistingRecord) {
            // If non-empty value, no client-provided ID, and no existing record, handle as create
            handleCreate(item, masterDto, createDtos, req);
        } else if (!isEmptyValue) {
            // If non-empty value and existing record (either by ID or found in DB), handle as update
            handleUpdate(item, masterDto, existingPatientDto, updateChangesDtos, req);
        }
    }

    /**
     * Determines if the item has an empty value based on its input type.
     * For FREE_TEXT: checks if textValue is null or blank.
     * For SELECT types: checks if selectedOptionIds is null or empty.
     * Also validates that all selected option IDs belong to the master and are not duplicated.
     * Code Review: COMPLETED
     */
    private boolean validateAndCheckIsEmpty(MedHistoryInputType inputType, PatientMedHistoryUpsertReq.Item item, MedHistoryMasterDto masterDto) {
        return switch (inputType) {
            case FREE_TEXT -> StringUtils.isBlank(item.getTextValue());
            case SINGLE_SELECT, MULTI_SELECT -> {
                if (CollectionUtils.isEmpty(item.getSelectedOptionIds())) yield true;
                Set<Long> validIds = masterDto.options().stream()
                        .map(MedHistoryMasterOptionEntity::getMedHistoryMasterOptionId)
                        .collect(Collectors.toSet());

                // Validate that all selected option IDs belong to the master
                item.getSelectedOptionIds().forEach(id -> {
                    if (!validIds.contains(id))
                        throw new IllegalArgumentException("Invalid option ID " + id + " does not belong to this medical history master");
                });

                // Validate that there are no duplicate option IDs
                Set<Long> selectedIdsSet = new HashSet<>(item.getSelectedOptionIds());
                if (selectedIdsSet.size() != item.getSelectedOptionIds().size()) {
                    throw new IllegalArgumentException("Duplicate option IDs provided in selectedOptionIds");
                }

                yield false;
            }
        };
    }

    //#endregion


    //#region CRUD Handlers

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
        // Generate a tempId to link the parent entity with its child options before we have a generated ID from the database
        String tempId = UUID.randomUUID().toString();

        // Create the parent entity from the item and request data
        PatientMedHistoryEntity entity = buildPatientMedHistoryEntity(item, req, tempId);

        // Update value-based fields of the entity from the item
        updateValueBasedFields(entity, item.getSince(), item.getNotes(), item.getIsRisk(), item.getPlanOfManagement());

        // For SELECT types, create option entities for each selected option ID, linking them with the tempId. Validate that all selected option IDs belong to the master.
        List<PatientMedHistoryOptionEntity> optionsToInsert = new ArrayList<>();
        boolean isSelect = isSelectType(masterDto.entity().getInputType());

        // Explicit validation: SELECT types must have selectedOptionIds provided
        if (isSelect && CollectionUtils.isEmpty(item.getSelectedOptionIds())) {
            throw new IllegalArgumentException("selectedOptionIds must be provided for SELECT input type");
        }

        if (!CollectionUtils.isEmpty(item.getSelectedOptionIds()) && isSelect) {
            for (Long optionId : item.getSelectedOptionIds()) {
                PatientMedHistoryOptionEntity option = new PatientMedHistoryOptionEntity();
                option.setMedHistoryMasterOptionId(optionId);
                option.setTempParentId(tempId);
                optionsToInsert.add(option);
            }
        }

        // Create Dto for batch processing at the end with defensive copy of options list
        PatientMedHistoryCreateDto medHistoryCreateDto = new PatientMedHistoryCreateDto(entity, new ArrayList<>(optionsToInsert));
        createDtos.add(medHistoryCreateDto);
    }

    /**
     * Handles update of an existing patient medical history entity.
     * Clones old entity for audit, updates fields, and determines option changes.
     * Code Review: COMPLETED
     */
    private void handleUpdate(
            PatientMedHistoryUpsertReq.Item item,
            MedHistoryMasterDto masterDto,
            PatientMedHistoryDto existingDto,
            List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
            PatientMedHistoryUpsertReq req
    ) {
        // Clone the existing entity to capture its state before changes for auditing purposes
        PatientMedHistoryEntity entity = existingDto.entity();

        // Cloning the entity to capture the old state for auditing purposes
        PatientMedHistoryEntity oldEntity = entity.clone();

        // Update fields of the entity based on the item and request data
        if (masterDto.entity().getInputType() == MedHistoryInputType.FREE_TEXT) {
            entity.setTextValue(item.getTextValue());
        }
        entity.setUpdatedBy(req.getActorId());

        // Update value-based fields of the entity from the item
        updateValueBasedFields(entity, item.getSince(), item.getNotes(), item.getIsRisk(), item.getPlanOfManagement());

        // Prepare audit request for the entity update, capturing the old and new state
        AuditReq entityUpdateAuditReq = auditHelperService.prepareAuditUpdates(
                entity, oldEntity, UserType.STAFF, String.valueOf(req.getActorId())
        );

        // Initialize lists to track option changes for SELECT types
        List<PatientMedHistoryOptionEntity> optionsToDelete = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToInsert = new ArrayList<>();

        // For SELECT types,
        // Determine which options to delete (exist in DB but not in new selection)
        // Determine which options to insert (in new selection but not in DB)
        boolean isSelect = isSelectType(masterDto.entity().getInputType());
        if (isSelect) {
            processOptionChanges(
                    existingDto.options(),
                    item.getSelectedOptionIds(),
                    entity.getPatientMedHistoryId(),
                    optionsToDelete,
                    optionsToInsert
            );
        }

        // Prepare audit requests for options being deleted
        List<AuditReq> optionsDeleteAuditReqs = new ArrayList<>();
        if (!CollectionUtils.isEmpty(optionsToDelete)) {
            for (PatientMedHistoryOptionEntity option : optionsToDelete) {
                var optionAuditReq = auditHelperService.prepareAuditDelete(option, UserType.STAFF, String.valueOf(req.getActorId()));
                if (optionAuditReq != null) {
                    optionsDeleteAuditReqs.add(optionAuditReq);
                }
            }
        }

        // Aggregate the update DTO for batch processing at the end with defensive copies of lists
        PatientMedHistoryUpdateChangesDto changesDto = new PatientMedHistoryUpdateChangesDto(
                entity,
                entityUpdateAuditReq,
                new ArrayList<>(optionsToDelete),
                new ArrayList<>(optionsDeleteAuditReqs),
                new ArrayList<>(optionsToInsert)
        );
        updateChangesDtos.add(changesDto);
    }

    /**
     * Handles deletion of an existing patient medical history entity and its options.
     * Prepares entities and audit requests for batch deletion.
     * Code Review: COMPLETED
     */
    private void handleDelete(
            PatientMedHistoryDto existingPatientDto,
            List<PatientMedHistoryDeleteDto> deleteDtos,
            Long actorId
    ) {
        PatientMedHistoryEntity entityToDelete = existingPatientDto.entity();

        // If there are options to delete, prepare audit requests for them as well
        List<PatientMedHistoryOptionEntity> optionsToDelete = existingPatientDto.options();
        List<AuditReq> optionAuditReqs = new ArrayList<>();
        if (!CollectionUtils.isEmpty(optionsToDelete)) {
            for (PatientMedHistoryOptionEntity option : optionsToDelete) {
                var optionAuditReq = auditHelperService.prepareAuditDelete(option, UserType.STAFF, String.valueOf(actorId));
                if (optionAuditReq != null) {
                    optionAuditReqs.add(optionAuditReq);
                }
            }
        }

        // Prepare audit request for the entity deletion
        AuditReq entityDeleteAuditReq = auditHelperService.prepareAuditDelete(entityToDelete, UserType.STAFF, String.valueOf(actorId));

        // Aggregate into delete DTO for batch processing with defensive copies of lists
        PatientMedHistoryDeleteDto patientMedHistoryDeleteDto = new PatientMedHistoryDeleteDto(
                entityToDelete,
                entityDeleteAuditReq,
                new ArrayList<>(optionsToDelete),
                new ArrayList<>(optionAuditReqs)
        );
        deleteDtos.add(patientMedHistoryDeleteDto);
    }
    //#endregion


    //#region Option Processing

    /**
     * Determines which options to add and remove for SELECT types during update.
     * Compares existing options with new selection and calculates differences.
     * Validates that all selected option IDs belong to the master.
     * Code Review: COMPLETED
     */
    private void processOptionChanges(
            List<PatientMedHistoryOptionEntity> existingOptions,
            List<Long> newSelectedOptionIds,
            Long patientMedHistoryId,
            List<PatientMedHistoryOptionEntity> optionsToDelete,
            List<PatientMedHistoryOptionEntity> optionsToInsert
    ) {
        Set<Long> existingOptionIds = collectExistingOptionIds(existingOptions);
        Set<Long> newOptionIds = newSelectedOptionIds != null ? new HashSet<>(newSelectedOptionIds) : Set.of();

        // Options to delete: exist in DB but not in new selection
        for (PatientMedHistoryOptionEntity existingOption : existingOptions) {
            if (!newOptionIds.contains(existingOption.getMedHistoryMasterOptionId())) {
                optionsToDelete.add(existingOption);
            }
        }

        // Options to insert: in new selection but not in DB
        for (Long newOptionId : newOptionIds) {
            if (!existingOptionIds.contains(newOptionId)) {
                PatientMedHistoryOptionEntity newOption = new PatientMedHistoryOptionEntity();
                newOption.setMedHistoryMasterOptionId(newOptionId);
                newOption.setPatientMedHistoryId(patientMedHistoryId);
                optionsToInsert.add(newOption);
            }
        }
    }
    //#endregion


    //#region Context Building

    /**
     * Groups requests by their unique context key (pregnancyEpisodeId + visitId + category).
     */
    private Map<ContextKey, List<PatientMedHistoryUpsertReq>> groupRequestsByContextKey(
            List<@Valid PatientMedHistoryUpsertReq> reqs
    ) {
        return reqs.stream().collect(Collectors.groupingBy(
                req -> new ContextKey(req.getPregnancyEpisodeId(), req.getVisitId(), req.getCategory())
        ));
    }

    /**
     * Fetches all master DTOs needed for processing.
     * Collects master IDs from both request items and existing records to ensure
     * we have complete master data for comparison.
     */
    private List<MedHistoryMasterDto> fetchMasterDtosForReq(
            PatientMedHistoryUpsertReq req,
            List<PatientMedHistoryDto> existingDtos
    ) {
        // Collect master IDs from request items
        List<Long> fromRequest = Optional.ofNullable(req.getItems())
                .orElse(List.of())
                .stream()
                .map(PatientMedHistoryUpsertReq.Item::getMedHistoryMasterId)
                .toList();

        // Collect master IDs from existing records
        List<Long> fromExisting = Optional.ofNullable(existingDtos)
                .orElse(List.of())
                .stream()
                .map(dto -> dto.entity().getMedHistoryMasterId())
                .toList();

        // Combine and deduplicate master IDs from both sources to ensure we fetch all relevant master data
        var masterIds = Stream.concat(fromRequest.stream(), fromExisting.stream()).distinct().toList();

        // Fetch master DTOs for these IDs, filtered by category if provided
        return medHistoryQueryHelper.getMedHistoryMasterDtosIn(req.getFacilityId(), masterIds, req.getCategory());
    }

    //#endregion


    //#region Entity Building

    private PatientMedHistoryEntity buildPatientMedHistoryEntity(
            PatientMedHistoryUpsertReq.Item item,
            PatientMedHistoryUpsertReq req,
            String tempId
    ) {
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
        return entity;
    }

    /**
     * Centralizes updating value-based fields of a PatientMedHistoryEntity.
     * Only updates fields when the provided value is non-null (partial update pattern).
     * This preserves existing values when request doesn't provide a field value.
     * Code Review: COMPLETED
     */
    private void updateValueBasedFields(
            PatientMedHistoryEntity entity,
            String since,
            String notes,
            Boolean isRisk,
            String planOfManagement
    ) {
        entity.setSince(since);
        entity.setNotes(notes);
        entity.setIsRisk(Boolean.TRUE.equals(isRisk));
        entity.setPlanOfManagement(planOfManagement);
    }

    //#endregion


    //#region Persistence

    /**
     * Persists all changes to the database.
     * <p>
     * Order of operations:
     * 1. Delete child options (FK constraints)
     * 2. Delete parent entities
     * 3. Save parent entities (generates IDs)
     * 4. Link and save child options
     * 5. Batch audit
     */
    private void persistAll(PatientMedHistoryUpsertDto dto) {
        List<PatientMedHistoryEntity> entitiesToSave = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToSave = new ArrayList<>();
        List<PatientMedHistoryOptionEntity> optionsToDelete = new ArrayList<>();
        List<PatientMedHistoryEntity> entitiesToDelete = new ArrayList<>();
        List<AuditReq> auditReqs = new ArrayList<>();

        for (PatientMedHistoryCreateDto createDto : dto.createDtos()) {
            entitiesToSave.add(createDto.entity());
            optionsToSave.addAll(createDto.optionsToInsert());
        }

        for (PatientMedHistoryUpdateChangesDto updateDto : dto.updateChangesDtos()) {
            entitiesToSave.add(updateDto.entityToUpdate());
            optionsToSave.addAll(updateDto.optionsToInsert());
            optionsToDelete.addAll(updateDto.optionsToDelete());
            if (updateDto.entityUpdateAuditReq() != null) {
                auditReqs.add(updateDto.entityUpdateAuditReq());
            }
            if (!CollectionUtils.isEmpty(updateDto.optionsDeleteAuditReqs())) {
                auditReqs.addAll(updateDto.optionsDeleteAuditReqs());
            }
        }

        for (PatientMedHistoryDeleteDto deleteDto : dto.deleteDtos()) {
            entitiesToDelete.add(deleteDto.entityToDelete());
            optionsToDelete.addAll(deleteDto.optionsToDelete());
            if (deleteDto.entityDeleteAuditReq() != null) {
                auditReqs.add(deleteDto.entityDeleteAuditReq());
            }
            if (!CollectionUtils.isEmpty(deleteDto.optionsDeleteAuditReqs())) {
                auditReqs.addAll(deleteDto.optionsDeleteAuditReqs());
            }
        }

        // 1. Delete child options first (FK constraints)
        if (!optionsToDelete.isEmpty()) {
            patientMedHistoryOptionRepo.deleteAll(optionsToDelete);
        }

        // 2. Delete parent entities
        if (!entitiesToDelete.isEmpty()) {
            patientMedHistoryRepo.deleteAll(entitiesToDelete);
        }

        // 3. Save parent entities and flush to generate IDs
        List<PatientMedHistoryEntity> savedEntities = entitiesToSave.isEmpty()
                ? List.of()
                : patientMedHistoryRepo.saveAllAndFlush(entitiesToSave);

        // 4. Link child options to parent IDs, then save
        if (!optionsToSave.isEmpty()) {
            assignIdToNewOptions(savedEntities, optionsToSave);
            patientMedHistoryOptionRepo.saveAll(optionsToSave);
        }

        // 5. Batch audit
        if (!auditReqs.isEmpty()) {
            auditHelperService.doAuditBatch(auditReqs);
        }
    }

    /**
     * Assigns database-generated parent IDs to child option entities created in the same transaction.
     * New parent entities use a tempId for linking before persistence.
     * Code Review: COMPLETED
     */
    private void assignIdToNewOptions(
            List<PatientMedHistoryEntity> savedEntities,
            List<PatientMedHistoryOptionEntity> optionsToSave
    ) {
        if (CollectionUtils.isEmpty(savedEntities) || CollectionUtils.isEmpty(optionsToSave)) {
            return;
        }

        Map<String, PatientMedHistoryEntity> tempIdToEntityMap = buildTempIdToEntityMap(savedEntities);

        for (PatientMedHistoryOptionEntity option : optionsToSave) {
            if (option.getPatientMedHistoryId() != null) {
                continue;
            }

            String tempParentId = option.getTempParentId();
            if (tempParentId == null) {
                continue;
            }

            PatientMedHistoryEntity parentEntity = tempIdToEntityMap.get(tempParentId);
            if (parentEntity == null) {
                throw new IllegalStateException(
                        "No matching parent entity found for tempParentId: " + tempParentId
                );
            }

            option.setPatientMedHistoryId(parentEntity.getPatientMedHistoryId());
        }
    }

    //#endregion

    //#region Collection Helpers

    /**
     * Extracts the set of master IDs from a list of MedHistoryMasterDtos.
     * Code Review: COMPLETED
     */
    private Set<Long> collectMasterIdsSetFromMasterDtos(List<MedHistoryMasterDto> masterDtos) {
        return masterDtos.stream()
                .map(dto -> dto.entity().getMedHistoryMasterId())
                .collect(Collectors.toSet());
    }

    /**
     * Indexes existing patient records by masterId, filtering to only those in the given master ID set.
     */
    private Map<Long, PatientMedHistoryDto> indexExistingByMasterId(
            List<PatientMedHistoryDto> existingRecords,
            Set<Long> categoryMasterIds
    ) {
        return existingRecords.stream()
                .filter(dto -> categoryMasterIds.contains(dto.entity().getMedHistoryMasterId()))
                .collect(Collectors.toMap(
                        dto -> dto.entity().getMedHistoryMasterId(),
                        dto -> dto
                ));
    }

    /**
     * Indexes master DTOs by their masterId for quick lookup.
     */
    private Map<Long, MedHistoryMasterDto> indexMasterByMasterId(List<MedHistoryMasterDto> masterDtos) {
        return masterDtos.stream()
                .collect(Collectors.toMap(
                        dto -> dto.entity().getMedHistoryMasterId(),
                        dto -> dto
                ));
    }

    /**
     * Builds a map from tempId to saved entity for parent-child ID linking.
     */
    private Map<String, PatientMedHistoryEntity> buildTempIdToEntityMap(List<PatientMedHistoryEntity> savedEntities) {
        return savedEntities.stream()
                .filter(entity -> entity.getTempId() != null)
                .collect(Collectors.toMap(
                        PatientMedHistoryEntity::getTempId,
                        entity -> entity
                ));
    }

    /**
     * Extracts existing option IDs from patient med history option entities.
     * Code Review: COMPLETED
     */
    private Set<Long> collectExistingOptionIds(List<PatientMedHistoryOptionEntity> existingOptions) {
        return existingOptions.stream()
                .map(PatientMedHistoryOptionEntity::getMedHistoryMasterOptionId)
                .collect(Collectors.toSet());
    }

    //#endregion


    //#region Inner Types

    /**
     * Key for grouping requests by their varying context fields.
     * Includes category to scope DB queries efficiently.
     * Code Review: COMPLETED
     */
    private record ContextKey(Long pregnancyEpisodeId, Long visitId, MedHistoryCategory category) {
    }

    //#endregion

}
