package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterOptionDuplicateException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryOptionUsedException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterOptionUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for handling all options-related logic during medical history master upsert.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Creating new options</li>
 *   <li>Renaming existing options</li>
 *   <li>Updating display order</li>
 *   <li>Activating / Deactivating options (no usage check required)</li>
 *   <li>Hard-deleting options (only if no patient usage; throws {@link MedHistoryOptionUsedException} otherwise)</li>
 *   <li>Validating option name uniqueness against the post-mutation active state</li>
 * </ul>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UpsertMedHistoryOptionsApi {

    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final AuditHelperService auditHelperService;

    // ===========================================================================================
    // Public Entry Point
    // ===========================================================================================

    /**
     * Main entry point: handles full option upsert for a given medical history master.
     * <p>
     * For CREATE master: pass {@code isUpdate = false}, existing options will be empty.
     * For UPDATE master: pass {@code isUpdate = true}, existing options loaded from DB.
     *
     * @param masterId   the medical history master ID (must be non-null, master already saved)
     * @param optionReqs the list of option upsert requests from the client
     * @param isUpdate   whether this is an update to an existing master
     * @param staffId    the current staff performing the operation
     * @throws MedHistoryMasterOptionDuplicateException if duplicate active option names detected
     * @throws MedHistoryOptionUsedException            if hard-delete attempted on used option
     */
    public void handleOptionsUpsert(
            Long masterId,
            List<MedHistoryMasterOptionUpsertReq> optionReqs,
            boolean isUpdate,
            Long staffId
    ) throws MedHistoryMasterOptionDuplicateException, MedHistoryOptionUsedException {

        // Fetch existing options from DB (empty list for CREATE)
        List<MedHistoryMasterOptionEntity> existingOptions = isUpdate
                ? medHistoryMasterOptionRepo.findAllByMedHistoryMasterId(masterId)
                : List.of();

        // Build lookup map: optionId → existingEntity
        Map<Long, MedHistoryMasterOptionEntity> existingOptionsMap = existingOptions.stream()
                .filter(e -> e.getMedHistoryMasterOptionId() != null)
                .collect(Collectors.toMap(MedHistoryMasterOptionEntity::getMedHistoryMasterOptionId, e -> e));

        // Validate post-mutation uniqueness (catches all edge cases including reactivation)
        validatePostMutationUniqueness(masterId, optionReqs, existingOptions, existingOptionsMap);

        // Collect requested IDs for delete detection
        Set<Long> requestedOptionIds = optionReqs.stream()
                .map(MedHistoryMasterOptionUpsertReq::getMedHistoryMasterOptionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Process creates and updates
        List<MedHistoryMasterOptionEntity> optionsToSave = new ArrayList<>();
        Map<Long, MedHistoryMasterOptionEntity> optionOldVersions = new HashMap<>();

        for (MedHistoryMasterOptionUpsertReq optionReq : optionReqs) {
            if (optionReq.getMedHistoryMasterOptionId() == null) {
                // CREATE
                optionsToSave.add(processCreate(optionReq, masterId, staffId));
            } else {
                // UPDATE (rename, displayOrder, activate/deactivate)
                MedHistoryMasterOptionEntity existingEntity = existingOptionsMap.get(optionReq.getMedHistoryMasterOptionId());
                if (existingEntity == null) {
                    throw new IllegalArgumentException(
                            "Option with ID " + optionReq.getMedHistoryMasterOptionId() +
                                    " not found or does not belong to this master"
                    );
                }

                // Clone old version for audit before modifying
                MedHistoryMasterOptionEntity oldOption = existingEntity.clone();
                processUpdate(optionReq, existingEntity, staffId);

                optionsToSave.add(existingEntity);
                optionOldVersions.put(existingEntity.getMedHistoryMasterOptionId(), oldOption);
            }
        }

        // Batch save all modified/new options
        medHistoryMasterOptionRepo.saveAll(optionsToSave);

        // Audit updated options
        for (MedHistoryMasterOptionEntity savedOption : optionsToSave) {
            MedHistoryMasterOptionEntity oldOption = optionOldVersions.get(savedOption.getMedHistoryMasterOptionId());
            if (oldOption != null) {
                auditHelperService.auditUpdates(savedOption, oldOption, UserType.STAFF, String.valueOf(staffId));
            }
        }

        // Process deletes (only for updates — options in DB but absent from request)
        if (isUpdate) {
            processDeletes(existingOptions, requestedOptionIds, masterId, staffId);
        }
    }

    // ===========================================================================================
    // Post-Mutation Uniqueness Validation
    // ===========================================================================================

    /**
     * Validates option name uniqueness against the POST-MUTATION active state.
     * <p>
     * This approach correctly handles all edge cases:
     * <ul>
     *   <li>Reactivating an inactive option that would conflict with an existing active name</li>
     *   <li>Deactivating one option and creating a new one with the same name</li>
     *   <li>Swapping names between two options</li>
     *   <li>Two new options with the same name in the same request</li>
     * </ul>
     *
     * @throws MedHistoryMasterOptionDuplicateException if any duplicate active names detected
     */
    private void validatePostMutationUniqueness(
            Long masterId,
            List<MedHistoryMasterOptionUpsertReq> optionReqs,
            List<MedHistoryMasterOptionEntity> existingOptions,
            Map<Long, MedHistoryMasterOptionEntity> existingOptionsMap
    ) throws MedHistoryMasterOptionDuplicateException {

        // Collect the IDs of all options present in the request
        Set<Long> requestedOptionIds = optionReqs.stream()
                .map(MedHistoryMasterOptionUpsertReq::getMedHistoryMasterOptionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Step 1: Gather names of existing active options that are NOT in the request
        //         (options not in request will be deleted, so they shouldn't count)
        //         BUT only include those that are currently active
        Set<String> postMutationActiveNames = new HashSet<>();
        Set<String> duplicateNames = new LinkedHashSet<>();

        for (MedHistoryMasterOptionEntity existing : existingOptions) {
            Long existingId = existing.getMedHistoryMasterOptionId();
            if (!requestedOptionIds.contains(existingId) ) {
                // This option is being deleted — skip it
                continue;
            }
            // Options in the request will be handled below — skip here
        }

        // Step 2: Process all options in the request to determine post-mutation active names
        for (MedHistoryMasterOptionUpsertReq optionReq : optionReqs) {
            boolean willBeActive = resolveWillBeActive(optionReq, existingOptionsMap);

            if (!willBeActive) {
                // Inactive after mutation — doesn't participate in uniqueness check
                continue;
            }

            String name = optionReq.getName();
            if (!postMutationActiveNames.add(name)) {
                // Duplicate found
                duplicateNames.add(name);
            }
        }

        // If any duplicates, throw with the first duplicate name
        if (!duplicateNames.isEmpty()) {
            String firstDuplicate = duplicateNames.iterator().next();
            throw new MedHistoryMasterOptionDuplicateException(firstDuplicate, masterId);
        }
    }

    /**
     * Resolves whether an option will be active after this mutation is applied.
     * <p>
     * Logic:
     * <ul>
     *   <li>NEW option (id is null): isActive defaults to true if not specified</li>
     *   <li>EXISTING option (id is not null): if isActive is specified in request, use that;
     *       otherwise, retain the current DB state</li>
     * </ul>
     */
    private boolean resolveWillBeActive(
            MedHistoryMasterOptionUpsertReq optionReq,
            Map<Long, MedHistoryMasterOptionEntity> existingOptionsMap
    ) {
        if (optionReq.getMedHistoryMasterOptionId() == null) {
            // New option: default to true if not specified
            return optionReq.getIsActive() == null || optionReq.getIsActive();
        }

        // Existing option: use request value if provided, else keep DB state
        if (optionReq.getIsActive() != null) {
            return optionReq.getIsActive();
        }

        MedHistoryMasterOptionEntity existing = existingOptionsMap.get(optionReq.getMedHistoryMasterOptionId());
        return existing != null && Boolean.TRUE.equals(existing.getIsActive());
    }

    // ===========================================================================================
    // Option Processing Methods
    // ===========================================================================================

    /**
     * Creates a new option entity from the request.
     */
    private MedHistoryMasterOptionEntity processCreate(
            MedHistoryMasterOptionUpsertReq optionReq,
            Long masterId,
            Long staffId
    ) {
        MedHistoryMasterOptionEntity entity = new MedHistoryMasterOptionEntity();
        entity.setMedHistoryMasterId(masterId);
        entity.setName(optionReq.getName());
        entity.setDisplayOrder(optionReq.getDisplayOrder());
        entity.setCreatedBy(staffId);
        entity.setUpdatedBy(staffId);

        // Handle isActive: default to true if not specified
        if (optionReq.getIsActive() != null && !optionReq.getIsActive()) {
            entity.setIsActive(false);
            entity.setInactivatedAt(LocalDateTime.now());
            entity.setInactiveReason(optionReq.getInactiveReason());
        } else {
            entity.setIsActive(true);
        }

        return entity;
    }

    /**
     * Updates an existing option entity: name, displayOrder, and activate/deactivate.
     * Modifies the entity in-place.
     */
    private void processUpdate(
            MedHistoryMasterOptionUpsertReq optionReq,
            MedHistoryMasterOptionEntity entity,
            Long staffId
    ) {
        // Update name (rename)
        entity.setName(optionReq.getName());

        // Update display order
        entity.setDisplayOrder(optionReq.getDisplayOrder());

        // Update staff
        entity.setUpdatedBy(staffId);

        // Handle activate / deactivate
        processActivateDeactivate(optionReq, entity);
    }

    /**
     * Handles the activate/deactivate state transition for an existing option.
     * <p>
     * Transitions:
     * <ul>
     *   <li>Active → Inactive: set inactivatedAt, inactiveReason</li>
     *   <li>Inactive → Active: clear inactivatedAt/inactiveReason, set activatedAt</li>
     *   <li>No change: do nothing</li>
     *   <li>isActive is null: retain current state (no change)</li>
     * </ul>
     */
    private void processActivateDeactivate(
            MedHistoryMasterOptionUpsertReq optionReq,
            MedHistoryMasterOptionEntity entity
    ) {
        Boolean requestedIsActive = optionReq.getIsActive();

        if (requestedIsActive == null) {
            // No change requested — retain current state
            return;
        }

        boolean currentlyActive = Boolean.TRUE.equals(entity.getIsActive());

        if (!requestedIsActive && currentlyActive) {
            // DEACTIVATING: Active → Inactive
            entity.setIsActive(false);
            entity.setInactivatedAt(LocalDateTime.now());
            entity.setInactiveReason(optionReq.getInactiveReason());
        } else if (requestedIsActive && !currentlyActive) {
            // REACTIVATING: Inactive → Active
            entity.setIsActive(true);
            entity.setActivatedAt(LocalDateTime.now());
            entity.setInactivatedAt(null);
            entity.setInactiveReason(null);
        } else {
            // No state change — just ensure the value is set
            entity.setIsActive(requestedIsActive);
        }
    }

    // ===========================================================================================
    // Deletion Logic
    // ===========================================================================================

    /**
     * Processes hard-deletes for options that exist in the DB but are absent from the request.
     * <p>
     * Rules:
     * <ul>
     *   <li>If the option has NO patient data usage → hard delete + audit</li>
     *   <li>If the option HAS patient data usage → throw {@link MedHistoryOptionUsedException}</li>
     * </ul>
     *
     * @throws MedHistoryOptionUsedException if one or more options cannot be deleted due to usage
     */
    private void processDeletes(
            List<MedHistoryMasterOptionEntity> existingOptions,
            Set<Long> requestedOptionIds,
            Long masterId,
            Long staffId
    ) throws MedHistoryOptionUsedException {

        for (MedHistoryMasterOptionEntity existingOption : existingOptions) {
            Long optionId = existingOption.getMedHistoryMasterOptionId();

            if (requestedOptionIds.contains(optionId)) {
                // Option is in the request — not a candidate for deletion
                continue;
            }

            // Check patient usage before deleting
            long patientDataCount = patientMedHistoryOptionRepo.countByMedHistoryMasterOptionId(optionId);

            if (patientDataCount > 0) {
                throw new MedHistoryOptionUsedException(
                        optionId,
                        existingOption.getName(),
                        patientDataCount
                );
            }

            // No usage — safe to hard delete
            medHistoryMasterOptionRepo.delete(existingOption);

            // Audit the deletion
            auditHelperService.auditDelete(existingOption, UserType.STAFF, staffId.toString());
        }
    }
}
