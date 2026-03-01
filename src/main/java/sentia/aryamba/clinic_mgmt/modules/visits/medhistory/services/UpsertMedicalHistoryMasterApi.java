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
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * API for upserting medical history master data.
 * <p>
 * Handles creation and update of medical history master records with proper validation,
 * exception handling, and audit trail integration.
 * <p>
 * Options logic is delegated to {@link UpsertMedHistoryOptionsApi}.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class UpsertMedicalHistoryMasterApi {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final AuditHelperService auditHelperService;
    private final StaffRepo staffRepo;
    private final MedHistoryDetailsApi medHistoryDetailsApi;
    private final UpsertMedHistoryOptionsApi upsertMedHistoryOptionsApi;

    /**
     * Creates or updates a medical history master record.
     * <p>
     * Validation flow:
     * <ul>
     *   <li>UPDATE: Validates master fields, then delegates options handling</li>
     *   <li>CREATE: Validates master fields, saves master, then delegates options handling</li>
     * </ul>
     *
     * @param staffId    the current staff performing the operation
     * @param facilityId the facility ID for the record
     * @param req        the upsert request
     * @return the complete medical history master details
     * @throws MedHistoryMasterUpsertException          for business logic errors
     * @throws MedHistoryMasterOptionDuplicateException for duplicate option names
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

        // Build and save master entity
        MedHistoryMasterEntity oldEntity = isUpdate ? existingEntity.clone() : null;
        MedHistoryMasterEntity masterEntity = buildMasterEntity(req, existingEntity, facilityId, staffId);
        masterEntity = medHistoryMasterRepo.save(masterEntity);

        // Audit master entity (for updates)
        if (isUpdate) {
            auditHelperService.auditUpdates(masterEntity, oldEntity, UserType.STAFF, String.valueOf(staffId));
        }

        // Delegate options handling to dedicated service
        if (req.getInputType() != MedHistoryInputType.FREE_TEXT) {
            upsertMedHistoryOptionsApi.handleOptionsUpsert(
                    masterEntity.getMedHistoryMasterId(),
                    req.getOptions(),
                    isUpdate,
                    staffId
            );
        }

        // Build and return response
        return medHistoryDetailsApi.getById(facilityId, masterEntity.getMedHistoryMasterId());
    }

    /**
     * Validates that options are consistent with inputType.
     */
    private void validateOptionsConsistency(MedHistoryMasterUpsertReq req) {
        if (req.getInputType() == MedHistoryInputType.FREE_TEXT) {
            if (!CollectionUtils.isEmpty(req.getOptions())) {
                throw new IllegalArgumentException("Options cannot be provided for FREE_TEXT input type");
            }
            if (req.getNoOptionLabel() != null || req.getNoOptionPosition() != null) {
                throw new IllegalArgumentException("NoOption feature is only available for select-based input types");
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
        if (!Objects.equals(existingEntity.getCategory(), req.getCategory())) {
            String message = String.format("Cannot change category during update. Current: %s, Requested: %s", existingEntity.getCategory(), req.getCategory());
            throw new IllegalArgumentException(message);
        }

        if (!Objects.equals(existingEntity.getInputType(), req.getInputType())) {
            String message = String.format("Cannot change inputType during update. Current: %s, Requested: %s", existingEntity.getInputType(), req.getInputType());
            throw new IllegalArgumentException(message);
        }

        if (!Objects.equals(existingEntity.getFacilityId(), facilityId)) {
            throw new IllegalArgumentException("Cannot change facilityId during update");
        }
    }

    /**
     * Validates uniqueness of name within category and facility.
     *
     * @throws MedHistoryMasterDuplicateException if duplicate name found
     */
    private void validateUniquenessWithActiveCheck(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity, Long facilityId) throws MedHistoryMasterDuplicateException {
        MedHistoryMasterEntity duplicateEntity;
        if (existingEntity == null) {
            duplicateEntity = medHistoryMasterRepo.findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrue(req.getCategory(), req.getName(), facilityId).orElse(null);
        } else {
            duplicateEntity = medHistoryMasterRepo.findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrueAndMedHistoryMasterIdNot(req.getCategory(), req.getName(), facilityId, req.getMedHistoryMasterId()).orElse(null);
        }
        if (duplicateEntity != null) {
            throw new MedHistoryMasterDuplicateException(duplicateEntity.getCategory(), duplicateEntity.getName());
        }
    }

    /**
     * Builds master entity from request and existing entity.
     */
    private MedHistoryMasterEntity buildMasterEntity(MedHistoryMasterUpsertReq req, MedHistoryMasterEntity existingEntity, Long facilityId, Long staffId) {
        MedHistoryMasterEntity entity = existingEntity != null ? existingEntity : new MedHistoryMasterEntity();

        // Set mutable fields for both create and update
        entity.setName(req.getName());
        entity.setDisplayDefault(req.getDisplayDefault());
        entity.setDisplayOrder(req.getDisplayOrder());
        entity.setNoOptionLabel(req.getNoOptionLabel());
        entity.setNoOptionPosition(req.getNoOptionPosition());
        entity.setUpdatedBy(staffId);

        // Handle isActive status
        if (req.getIsActive() != null) {
            if (!req.getIsActive() && (existingEntity == null || existingEntity.getIsActive())) {
                // Deactivating
                entity.setIsActive(false);
                entity.setInactivatedAt(LocalDateTime.now());
                entity.setInactiveReason(req.getInactiveReason());
            } else if (req.getIsActive() && (existingEntity != null && !existingEntity.getIsActive())) {
                // Reactivating
                entity.setIsActive(true);
                entity.setInactivatedAt(null);
                entity.setInactiveReason(null);
            } else {
                entity.setIsActive(req.getIsActive());
            }
        }

        // Set immutable fields only for create
        if (existingEntity == null) {
            entity.setCategory(req.getCategory());
            entity.setInputType(req.getInputType());
            entity.setFacilityId(facilityId);
            entity.setCreatedBy(staffId);
            if (req.getIsActive() == null) {
                entity.setIsActive(true);
            }
        }

        return entity;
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
                .findMaxDisplayOrderByFacilityIdAndCategory(facilityId, category).orElse(1);
    }
}
