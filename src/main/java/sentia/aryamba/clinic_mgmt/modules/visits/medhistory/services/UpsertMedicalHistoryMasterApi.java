package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterOptionUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * API for upserting medical history master data.
 * <p>
 * Handles creation and update of medical history master records with proper validation,
 * exception handling, and audit trail integration.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class UpsertMedicalHistoryMasterApi {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final AuditHelperService auditHelperService;
    private final StaffRepo staffRepo;
    private final MedHistoryDtoMapper dtoMapper;

    /**
     * Creates or updates a medical history master record.
     * <p>
     * Validation flow:
     * <ul>
     *   <li>UPDATE: Validates options against DB BEFORE saving master</li>
     *   <li>CREATE: Validates options within request, saves master, then re-validates against DB</li>
     * </ul>
     *
     * @param staffId    the current staff performing the operation
     * @param facilityId the facility ID for the record
     * @param req        the upsert request
     * @return the complete medical history master details
     * @throws MedHistoryMasterUpsertException          for business logic errors
     * @throws MedHistoryMasterOptionDuplicateException for duplicate option names
     * @throws IllegalArgumentException                 for invalid input parameters
     * @throws IllegalStateException                    for invalid state operations
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MedHistoryMasterDetails upsert(
            @NotNull Long staffId,
            @NotNull Long facilityId,
            @NotNull @Valid MedHistoryMasterUpsertReq req
    ) throws MedHistoryMasterUpsertException, MedHistoryMasterOptionDuplicateException {

        // Validate staff belongs to the facility (DB check)
        if (!staffRepo.existsByFacilityIdAndStaffId(facilityId, staffId)) {
            throw new IllegalArgumentException("Staff does not belong to the specified facility");
        }

        // Trim request strings
        StringTrimmer.trimAllStringsToNull(req);

        // Determine operation type (null = create, non-null = update)
        boolean isUpdate = req.getMedHistoryMasterId() != null;

        // Validate InputType & Options consistency
        validateOptionsConsistency(req);

        // Fetch existing entity (for updates)
        MedHistoryMasterEntity existingEntity = null;
        if (isUpdate) {
            existingEntity = fetchAndValidateExistingEntity(req.getMedHistoryMasterId());
            validateImmutability(req, existingEntity, facilityId);
        }

        // Validate uniqueness with active check
        validateUniquenessWithActiveCheck(req, existingEntity, facilityId);

        // Pre-validate options (request-only check for CREATE, full DB check for UPDATE)
        preValidateOptions(req, existingEntity);

        // Build and save master entity
        MedHistoryMasterEntity oldEntity = isUpdate ? existingEntity.clone() : null;
        MedHistoryMasterEntity masterEntity = buildMasterEntity(req, existingEntity, facilityId, staffId);
        masterEntity = medHistoryMasterRepo.save(masterEntity);

        // For CREATE: re-validate options against DB (now we have masterId)
        if (!isUpdate && req.getInputType() != MedHistoryInputType.FREE_TEXT) {
            validateOptionsUniquenessWithinMaster(masterEntity.getMedHistoryMasterId(), req.getOptions(), false);
        }

        // Audit master entity (for updates)
        if (isUpdate) {
            auditHelperService.auditUpdates(masterEntity, oldEntity, UserType.STAFF, String.valueOf(staffId));
        }

        // Handle options
        handleOptionsUpsert(req, masterEntity, isUpdate, staffId);

        // Build and return response
        return getById(facilityId, masterEntity.getMedHistoryMasterId());
    }

    /**
     * Validates that options are consistent with inputType.
     */
    private void validateOptionsConsistency(MedHistoryMasterUpsertReq req) {
        if (req.getInputType() == MedHistoryInputType.FREE_TEXT) {
            if (!CollectionUtils.isEmpty(req.getOptions())) {
                throw new IllegalArgumentException("Options cannot be provided for FREE_TEXT input type");
            }
        } else {
            // SINGLE_SELECT or MULTI_SELECT require at least one option
            if (CollectionUtils.isEmpty(req.getOptions())) {
                throw new IllegalArgumentException("Options are required for " + req.getInputType() + " input type");
            }
        }
    }

    /**
     * Fetches and validates an existing master entity.
     *
     * @return MedHistoryMasterEntity the fetched entity
     * @throws MedHistoryMasterNotFoundException if entity not found
     */
    private MedHistoryMasterEntity fetchAndValidateExistingEntity(Long medHistoryMasterId) throws MedHistoryMasterNotFoundException {
        return medHistoryMasterRepo.findById(medHistoryMasterId).orElseThrow(() -> new MedHistoryMasterNotFoundException(medHistoryMasterId));
    }

    /**
     * Validates that immutable fields (category, inputType, facilityId) have not changed.
     *
     * @throws IllegalArgumentException if immutable fields changed
     */
    private void validateImmutability(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity, Long facilityId) {
        // Check category immutability
        if (!Objects.equals(existingEntity.getCategory(), req.getCategory())) {
            String message = String.format("Cannot change category during update. Current: %s, Requested: %s", existingEntity.getCategory(), req.getCategory());
            throw new IllegalArgumentException(message);
        }

        // Check inputType immutability
        if (!Objects.equals(existingEntity.getInputType(), req.getInputType())) {
            String message = String.format("Cannot change inputType during update. Current: %s, Requested: %s", existingEntity.getInputType(), req.getInputType());
            throw new IllegalArgumentException(message);
        }

        // Check facilityId immutability
        if (!Objects.equals(existingEntity.getFacilityId(), facilityId)) {
            throw new IllegalArgumentException("Cannot change facilityId during update");
        }
    }

    /**
     * Validates uniqueness of name within category and facility.
     * Throws specific exception if duplicate exists with active records.
     *
     * @throws MedHistoryMasterDuplicateException if duplicate name found
     */
    private void validateUniquenessWithActiveCheck(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity, Long facilityId) throws MedHistoryMasterDuplicateException {
        MedHistoryMasterEntity duplicateEntity;

        if (existingEntity == null) {
            // Create: find if name exists in category and facility
            duplicateEntity = medHistoryMasterRepo.findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrue(req.getCategory(), req.getName(), facilityId).orElse(null);
        } else {
            // Update: find if name exists in category and facility, excluding current ID
            duplicateEntity = medHistoryMasterRepo.findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrueAndMedHistoryMasterIdNot(req.getCategory(), req.getName(), facilityId, req.getMedHistoryMasterId()).orElse(null);
        }
        if (duplicateEntity != null) {
            String duplicateName = duplicateEntity.getName();
            throw new MedHistoryMasterDuplicateException(duplicateEntity.getCategory(), duplicateName);
        }
    }

    /**
     * Pre-validates options before saving master entity.
     * For UPDATE: validates against DB using existing masterId.
     * For CREATE: validates only within request (no DB check).
     *
     * @throws MedHistoryMasterOptionDuplicateException if duplicate option names found
     */
    private void preValidateOptions(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity) throws MedHistoryMasterOptionDuplicateException {
        // Skip if FREE_TEXT type
        if (req.getInputType() == MedHistoryInputType.FREE_TEXT) {
            return;
        }

        List<MedHistoryMasterOptionUpsertReq> optionReqs = req.getOptions();
        boolean isUpdate = existingEntity != null;
        Long masterId = isUpdate ? existingEntity.getMedHistoryMasterId() : null;

        // For UPDATE: validate against DB using existing masterId
        // For CREATE: only validate within request
        validateOptionsUniquenessWithinMaster(masterId, optionReqs, isUpdate);
    }

    /**
     * Builds master entity from request and existing entity.
     *
     * @return MedHistoryMasterEntity the built entity
     */
    private MedHistoryMasterEntity buildMasterEntity(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity, Long facilityId, Long staffId) {
        MedHistoryMasterEntity entity = existingEntity != null ? existingEntity : new MedHistoryMasterEntity();

        // Set mutable fields for both create and update
        entity.setName(req.getName());
        entity.setDisplayDefault(req.getDisplayDefault());
        entity.setDisplayOrder(req.getDisplayOrder());
        entity.setUpdatedBy(staffId);

        // Set immutable fields only for create
        if (existingEntity == null) {
            entity.setCategory(req.getCategory());
            entity.setInputType(req.getInputType());
            entity.setFacilityId(facilityId);
            entity.setCreatedBy(staffId);
        }

        return entity;
    }

    /**
     * Handles upsert of options.
     *
     * @throws MedHistoryMasterOptionHasPatientDataException if option has patient data links
     */
    private void handleOptionsUpsert(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity masterEntity, boolean isUpdate, Long staffId) throws MedHistoryMasterOptionHasPatientDataException {

        // Skip if FREE_TEXT type
        if (req.getInputType() == MedHistoryInputType.FREE_TEXT) {
            return;
        }

        Long masterId = masterEntity.getMedHistoryMasterId();
        List<MedHistoryMasterOptionUpsertReq> optionReqs = req.getOptions();

        // Fetch existing options (for updates)
        List<MedHistoryMasterOptionEntity> existingOptions = null;
        if (isUpdate) {
            existingOptions = medHistoryMasterOptionRepo.findAllByMedHistoryMasterId(masterId);
        }

        // Create map of existing options by ID for quick lookup
        Map<Long, MedHistoryMasterOptionEntity> existingOptionsMap = existingOptions != null ? existingOptions.stream().filter(e -> e.getMedHistoryMasterOptionId() != null).collect(Collectors.toMap(MedHistoryMasterOptionEntity::getMedHistoryMasterOptionId, e -> e)) : Map.of();

        // Collect all requested option IDs
        Set<Long> requestedOptionIds = optionReqs.stream().map(MedHistoryMasterOptionUpsertReq::getMedHistoryMasterOptionId).filter(Objects::nonNull).collect(Collectors.toSet());

        // Track options to update and their old versions for audit
        List<MedHistoryMasterOptionEntity> optionsToSave = new ArrayList<>();
        Map<Long, MedHistoryMasterOptionEntity> optionOldVersions = new HashMap<>();

        for (MedHistoryMasterOptionUpsertReq optionReq : optionReqs) {
            MedHistoryMasterOptionEntity optionEntity;

            if (optionReq.getMedHistoryMasterOptionId() != null) {
                // Update existing option - NO patient data check needed for rename/displayOrder
                optionEntity = existingOptionsMap.get(optionReq.getMedHistoryMasterOptionId());

                if (optionEntity == null) {
                    throw new IllegalArgumentException("Option with ID " + optionReq.getMedHistoryMasterOptionId() + " not found or does not belong to this master");
                }

                // Clone old version for audit before modifying
                MedHistoryMasterOptionEntity oldOption = optionEntity.clone();
                optionEntity.setName(optionReq.getName());
                optionEntity.setDisplayOrder(optionReq.getDisplayOrder());
                optionEntity.setUpdatedBy(staffId);

                optionsToSave.add(optionEntity);
                optionOldVersions.put(optionEntity.getMedHistoryMasterOptionId(), oldOption);
            } else {
                // Create new option - NO patient data check needed
                optionEntity = new MedHistoryMasterOptionEntity();
                optionEntity.setMedHistoryMasterId(masterId);
                optionEntity.setName(optionReq.getName());
                optionEntity.setDisplayOrder(optionReq.getDisplayOrder());
                optionEntity.setCreatedBy(staffId);
                optionEntity.setUpdatedBy(staffId);

                optionsToSave.add(optionEntity);
            }
        }

        // Save all modified/new options
        medHistoryMasterOptionRepo.saveAll(optionsToSave);

        // Audit option updates (only updated options with old versions)
        for (MedHistoryMasterOptionEntity newOption : optionsToSave) {
            Long optionId = newOption.getMedHistoryMasterOptionId();
            MedHistoryMasterOptionEntity oldOption = optionOldVersions.get(optionId);

            if (oldOption != null) {
                // This was an update - audit it
                auditHelperService.auditUpdates(newOption, oldOption, UserType.STAFF, String.valueOf(staffId));
            }
            // New options (oldOption == null) don't need to audit for creation
        }

        // Identify and delete options not in request (only for updates)
        if (isUpdate && existingOptions != null) {
            for (MedHistoryMasterOptionEntity existingOption : existingOptions) {
                Long optionId = existingOption.getMedHistoryMasterOptionId();
                if (!requestedOptionIds.contains(optionId)) {
                    // Validate no patient data links before deleting
                    validateNoExistingOptionDataLinksForDeletion(existingOption, masterId);

                    // Soft delete
                    existingOption.setIsActive(false);
                    existingOption.setInactivatedAt(LocalDateTime.now());
                    existingOption.setUpdatedBy(staffId);
                    medHistoryMasterOptionRepo.save(existingOption);

                    // Audit deletion (deprecated method used as we have staffId string, not CurrentStaff object)
                    auditHelperService.auditDelete(existingOption, UserType.STAFF, staffId.toString());
                }
            }
        }
    }

    /**
     * Validates that option names are unique within a medical history master.
     * Checks for duplicates among active options only.
     * <p>
     * Optimized to use a single DB query instead of N queries.
     *
     * @throws MedHistoryMasterOptionDuplicateException if duplicate active option names exist
     */
    private void validateOptionsUniquenessWithinMaster(Long masterId, List<MedHistoryMasterOptionUpsertReq> optionReqs, boolean isUpdate) throws MedHistoryMasterOptionDuplicateException {
        // Use a set to track option names within this request (catch duplicates in request itself)
        Set<String> requestNames = new HashSet<>();

        // Check for duplicate within the same request
        for (MedHistoryMasterOptionUpsertReq optionReq : optionReqs) {
            String optionName = optionReq.getName();
            if (!requestNames.add(optionName)) {
                throw new MedHistoryMasterOptionDuplicateException(optionName, masterId);
            }
        }

        // Skip DB check for CREATE operations (will be done after master is saved)
        // For UPDATE operations, perform DB validation with single query
        if (isUpdate && masterId != null) {
            // Fetch all active options for this master in a single query
            List<MedHistoryMasterOptionEntity> existingOptions =
                    medHistoryMasterOptionRepo.findAllByMedHistoryMasterIdAndIsActiveTrue(masterId);

            // Collect IDs of options being updated in this request
            Set<Long> updatingOptionIds = optionReqs.stream().map(MedHistoryMasterOptionUpsertReq::getMedHistoryMasterOptionId).filter(Objects::nonNull).collect(Collectors.toSet());

            // Create a map of existing option names for O(1) lookup
            Map<String, MedHistoryMasterOptionEntity> existingOptionNames = existingOptions.stream().filter(opt -> !updatingOptionIds.contains(opt.getMedHistoryMasterOptionId())).collect(Collectors.toMap(MedHistoryMasterOptionEntity::getName, opt -> opt));

            // Check each requested option against existing names
            for (MedHistoryMasterOptionUpsertReq optionReq : optionReqs) {
                Long optionId = optionReq.getMedHistoryMasterOptionId();
                String optionName = optionReq.getName();

                MedHistoryMasterOptionEntity existingOption = existingOptionNames.get(optionName);
                if (existingOption != null) {
                    // Create: check if name exists in DB
                    if (optionId == null) {
                        throw new MedHistoryMasterOptionDuplicateException(optionName, masterId);
                    }
                    // Update: check if name exists and belongs to different option
                    if (!existingOption.getMedHistoryMasterOptionId().equals(optionId)) {
                        throw new MedHistoryMasterOptionDuplicateException(optionName, masterId);
                    }
                }
            }
        }
    }

    /**
     * Validates that option has no patient data links before deletion.
     *
     * @throws MedHistoryMasterOptionHasPatientDataException if patient data exists
     */
    private void validateNoExistingOptionDataLinksForDeletion(MedHistoryMasterOptionEntity option, Long medHistoryMasterId) throws MedHistoryMasterOptionHasPatientDataException {

        long patientDataCount = patientMedHistoryOptionRepo.countByMedHistoryMasterOptionId(option.getMedHistoryMasterOptionId());

        if (patientDataCount > 0) {
            throw new MedHistoryMasterOptionHasPatientDataException(option.getMedHistoryMasterOptionId(), medHistoryMasterId, option.getName(), patientDataCount);
        }
    }

    /**
     * Deactivates a medical history master record.
     *
     * @param staffId            the current staff performing the operation
     * @param facilityId         the facility ID
     * @param medHistoryMasterId the master ID to deactivate
     * @param reason             reason for deactivation
     * @throws MedHistoryMasterNotFoundException if entity not found
     * @throws IllegalArgumentException          if already inactive or facility mismatch
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deactivate(
            @NotNull Long staffId,
            @NotNull Long facilityId,
            @NotNull Long medHistoryMasterId,
            @TrimmedSize(max = EntityConst.INACTIVE_REASON_MAX_LEN) String reason
    ) throws MedHistoryMasterNotFoundException {
        // Validate staff belongs to the facility
        if (!staffRepo.existsByFacilityIdAndStaffId(facilityId, staffId)) {
            throw new IllegalArgumentException("Staff does not belong to the specified facility");
        }

        // Fetch entity and validate existence and facility
        MedHistoryMasterEntity entity = medHistoryMasterRepo
                .findByFacilityIdAndMedHistoryMasterId(facilityId, medHistoryMasterId).orElse(null);
        if (entity == null) {
            throw new MedHistoryMasterNotFoundException(medHistoryMasterId);
        }

        // Check if already inactive
        if (!entity.getIsActive()) {
            throw new IllegalArgumentException("Medical history master is already inactive");
        }

        // Clone for Audit
        MedHistoryMasterEntity oldEntity = entity.clone();

        // Deactivate
        entity.setIsActive(false);
        entity.setInactivatedAt(LocalDateTime.now());
        entity.setUpdatedBy(staffId);
        entity.setInactiveReason(reason);
        medHistoryMasterRepo.save(entity);

        // Audit deletion
        auditHelperService.auditUpdates(entity, oldEntity, UserType.STAFF, String.valueOf(staffId));
    }

    /**
     * Gets medical history master details by ID.
     * Includes usage counts for the master and its options.
     *
     * @throws MedHistoryMasterNotFoundException if entity not found
     * @throws IllegalArgumentException          if facility mismatch
     */
    public MedHistoryMasterDetails getById(
            @NotNull Long facilityId,
            @NotNull Long medHistoryMasterId
    ) throws MedHistoryMasterNotFoundException {
        MedHistoryMasterEntity entity = medHistoryMasterRepo.findByFacilityIdAndMedHistoryMasterId(facilityId,
                medHistoryMasterId).orElse(null);
        if (entity == null) {
            throw new MedHistoryMasterNotFoundException(medHistoryMasterId);
        }

        // Count master usage (number of patients using this medical history)
        Long masterUsageCount = patientMedHistoryRepo.countByMedHistoryMasterId(medHistoryMasterId);

        List<MedHistoryMasterOptionEntity> optionEntities = null;
        Map<Long, Long> optionUsageCounts = null;

        if (entity.getInputType().equals(MedHistoryInputType.MULTI_SELECT) || entity.getInputType().equals(MedHistoryInputType.SINGLE_SELECT)) {
            optionEntities = medHistoryMasterOptionRepo.findAllByMedHistoryMasterId(medHistoryMasterId);
            // Build usage count map for options
            if (!CollectionUtils.isEmpty(optionEntities)) {
                optionUsageCounts = new HashMap<>();
                for (MedHistoryMasterOptionEntity option : optionEntities) {
                    long optionUsage = patientMedHistoryOptionRepo.countByMedHistoryMasterOptionId(option.getMedHistoryMasterOptionId());
                    optionUsageCounts.put(option.getMedHistoryMasterOptionId(), optionUsage);
                }
            }
        }

        return dtoMapper.buildMedHistoryMasterDetails(entity, optionEntities, masterUsageCount, optionUsageCounts);
    }

    /**
     * Gets the maximum display order for medical history master records
     * within a given facility and category.
     *
     * @param facilityId the facility ID
     * @param category   the medical history category
     * @return the maximum display order, or 0 if no records exist
     */
    public int getMaxDisplayOrder(
            @NotNull Long facilityId,
            @NotNull MedHistoryCategory category
    ) {
        return medHistoryMasterRepo
                .findTopByFacilityIdAndCategoryOrderByDisplayOrderDesc(facilityId, category).orElse(1);
    }
}
