package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.config.BranchConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Branch Operations
 * - Create
 * - Update
 * - Deactivate
 * - Upload Logo
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class BranchUpsertService {

    private final FacilityHelper facilityHelper;
    private final BranchRepo branchRepo;
    private final BranchDtoMapper branchDtoMapper;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final BranchConfig branchConfig;
    private final LocalFileStorageService localFileStorageService;
    private final StaffAccessService staffAccessService;

    //#region Create Branch

    /**
     * Entry point for creating a new branch.
     * Code Review: COMPLETED
     */
    @Transactional
    public BranchDetails createBranch(@NotNull CurrentStaff actor, @NotNull @Valid BranchUpsertReq req) {
        checkAccess(actor, Permissions.BRANCH_CREATE, req.getFacilityId(), null, this::failCreateBranch);

        StringTrimmer.trimAllStringsToNull(req);
        facilityHelper.fetchAndAssertFacilityActive(req.getFacilityId(), ms.get(MBranch.create_branch_failed_title));
        checkBranchNameUniqueness(req.getFacilityId(), req.getName(), null, false);
        BranchEntity entity = new BranchEntity();
        BranchEntity savedEntity = prepareAndPersist(entity, req, actor, false);
        return branchDtoMapper.mapToDetails(savedEntity);
    }

    /**
     * Wraps an HttpError for branch creation failure.
     * Code Review: COMPLETED
     */
    private HttpException failCreateBranch(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.create_branch_failed_title), error);
    }
    //#endregion

    //#region Update Branch

    /**
     * Entry point for updating an existing facility branch.
     * Code Review: COMPLETED
     */
    @Transactional
    public BranchDetails updateBranch(@NotNull CurrentStaff actor, @NotNull @Valid BranchUpsertReq req) {
        checkAccess(actor, Permissions.BRANCH_EDIT, null, req.getBranchId(), this::failUpdateBranch);

        StringTrimmer.trimAllStringsToNull(req);

        BranchEntity existingBranch = branchRepo.findById(req.getBranchId()).orElse(null);
        if (existingBranch == null) {
            throw failUpdateBranch(HttpError.notFound(ms.get(MBranch.common_branch_not_found_detail)));
        }

        if (!existingBranch.getFacilityId().equals(req.getFacilityId())) {
            throw failUpdateBranch(HttpError.badRequest(ms.get(MBranch.common_branch_facility_mismatch_detail)));
        }

        checkBranchNameUniqueness(req.getFacilityId(), req.getName(), req.getBranchId(), true);

        BranchEntity oldEntity = existingBranch.clone();
        BranchEntity updatedEntity = prepareAndPersist(existingBranch, req, actor, true);

        auditHelperService.auditUpdates(updatedEntity, oldEntity, actor);

        return branchDtoMapper.mapToDetails(updatedEntity);
    }

    /**
     * Wraps an HttpError for branch update failure.
     * Code Review: COMPLETED
     */
    private HttpException failUpdateBranch(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.update_branch_failed_title), error);
    }
    //#endregion

    //#region Upsert Helpers

    /**
     * Checks permission and resource ownership.
     */
    private void checkAccess(CurrentStaff actor, String permission, Long facilityId, Long branchId, Function<HttpError, HttpException> errorFn) {
        if (!actor.isSuperAdmin()) {
            staffAccessService.checkPermission(actor, permission);
            if (facilityId != null && !facilityId.equals(actor.getFacilityId())) {
                throw errorFn.apply(HttpError.forbidden(ms.get(MBranch.common_branch_update_access_denied_detail)));
            }
            if (branchId != null && !branchId.equals(actor.getBranchId())) {
                throw errorFn.apply(HttpError.forbidden(ms.get(MBranch.common_branch_update_access_denied_detail)));
            }
        }
    }

    /**
     * Checks if a branch name is unique within the given facility.
     * Code Review: COMPLETED
     */
    private void checkBranchNameUniqueness(Long facilityId, String name, Long branchId, boolean isUpdate) {
        boolean nameExists;
        if (branchId == null) {
            nameExists = branchRepo.existsByFacilityIdAndNameIgnoreCase(facilityId, name);
        } else {
            nameExists = branchRepo.existsByFacilityIdAndNameIgnoreCaseAndBranchIdNot(facilityId, name, branchId);
        }

        if (nameExists) {
            HttpException exception;
            if (isUpdate) {
                exception = failUpdateBranch(HttpError.conflict(ms.get(MBranch.upsert_branch_name_conflict_detail)));
            } else {
                exception = failCreateBranch(HttpError.conflict(ms.get(MBranch.upsert_branch_name_conflict_detail)));
            }
            throw exception;
        }
    }


    /**
     * Prepares the branch entity with request data and handles persistence.
     * Code Review: COMPLETED
     */
    private BranchEntity prepareAndPersist(BranchEntity entity, BranchUpsertReq req, CurrentStaff actor, boolean isUpdate) {
        if (!isUpdate) {
            entity.setFacilityId(req.getFacilityId());
            entity.setCreatedBy(Long.valueOf(actor.getActorId()));
            entity.setCreatedAt(LocalDateTime.now());
            entity.setIsActive(true);
            entity.setActivatedAt(LocalDateTime.now());
        }

        entity.setUpdatedBy(Long.valueOf(actor.getActorId()));
        entity.setUpdatedAt(LocalDateTime.now());

        entity.setType(req.getType());
        entity.setName(req.getName());
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLandmark(req.getAddressLandmark());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setPincode(req.getPincode());
        entity.setCountry(req.getCountry());
        entity.setContactNumber(req.getContactNumber());
        entity.setWebsite(req.getWebsite());
        entity.setEmail(req.getEmail());

        return branchRepo.save(entity);
    }
    //#endregion

    //#region Deactivate Branch

    /**
     * Handles the deactivation of a branch with a specified reason.
     * Code Review: COMPLETED
     */
    @Transactional
    public BranchDetails deactivateBranch(@NotNull CurrentStaff actor, @NotNull Long facilityId, @NotNull Long branchId, @NotNull @Valid DeactivateEntityReq req) {
        checkAccess(actor, Permissions.BRANCH_DEACTIVATE, null, branchId, this::failDeactivateBranch);

        // Fetch Branch
        BranchEntity branch = branchRepo.findById(branchId).orElse(null);
        if (branch == null) {
            throw failDeactivateBranch(HttpError.notFound(ms.get(MBranch.common_branch_not_found_detail)));
        }
        // Make Sure Branch Belongs to Facility
        if (!branch.getFacilityId().equals(facilityId)) {
            throw failDeactivateBranch(HttpError.badRequest(ms.get(MBranch.common_branch_facility_mismatch_detail)));
        }

        // If already inactive, throw error
        if (Boolean.FALSE.equals(branch.getIsActive())) {
            throw failDeactivateBranch(HttpError.conflict(ms.get(MBranch.deactivate_branch_already_inactive_detail)));
        }

        // Perform Deactivation
        BranchEntity oldEntity = branch.clone();

        branch.setIsActive(false);
        branch.setInactivatedAt(LocalDateTime.now());
        branch.setInactivatedReason(req.getReason());

        branch.setUpdatedBy(Long.valueOf(actor.getActorId()));
        branch.setUpdatedAt(LocalDateTime.now());

        branch = branchRepo.save(branch);
        auditHelperService.auditUpdates(branch, oldEntity, actor);

        return branchDtoMapper.mapToDetails(branch);
    }

    /**
     * Wraps an HttpError for branch deactivation failure.
     * Code Review: COMPLETED
     */
    private HttpException failDeactivateBranch(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.deactivate_branch_failed_title), error);
    }
    //#endregion

    //#region Upload Logo

    /**
     * Handles the upload and storage of a branch logo image.
     * Code Review: COMPLETED
     */
    @Transactional
    public BranchDetails uploadLogo(@NotNull CurrentStaff actor, Long facilityId, @NotNull Long branchId, @NotNull MultipartFile file) {
        checkAccess(actor, Permissions.BRANCH_EDIT, null, branchId, this::failUploadLogo);

        // Fetch Branch
        BranchEntity branch = branchRepo.findById(branchId)
                .orElseThrow(() -> failUploadLogo(HttpError.notFound(ms.get(MBranch.common_branch_not_found_detail))));

        // Make Sure Branch Belongs to Facility
        if (!branch.getFacilityId().equals(facilityId)) {
            throw failUploadLogo(HttpError.forbidden(ms.get(MBranch.common_branch_facility_mismatch_detail)));
        }

        // Validate File Size
        long maxSizeBytes = branchConfig.getLogoMaxFileSize().toBytes();
        if (file.getSize() > maxSizeBytes) {
            String formattedSize = FileSizeUtils.bytesToHumanReadable(maxSizeBytes);
            String detail = ms.get(MBranch.upload_branch_logo_file_size, formattedSize);
            throw failUploadLogo(HttpError.badRequest(detail));
        }

        // Validate File Extension
        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        if (ext == null) ext = "";
        ext = ext.toLowerCase();
        if (!branchConfig.getLogoAllowedExtensions().contains(ext.toLowerCase())) {
            String formattedExtensions = String.join(", ", branchConfig.getLogoAllowedExtensions());
            String detail = ms.get(MBranch.upload_branch_logo_file_type, formattedExtensions);
            throw failUploadLogo(HttpError.badRequest(detail));
        }

        // Save File & Update Entity
        try {
            SaveFileRes saveFileRes = localFileStorageService.saveFile(file, branchConfig.getLogoStorageDir());
            BranchEntity oldEntity = branch.clone();

            // Cleanup old logo if it exists
            if (branch.getLogo() != null) {
                try {
                    localFileStorageService.deleteFile(branch.getLogo());
                } catch (Exception e) {
                    log.warn("Failed to delete old logo for branch while uploading {}: {}", branchId, e.getMessage());
                }
            }

            // Update Branch Entity
            branch.setLogo(saveFileRes.getRelativeURL());
            branch.setUpdatedBy(Long.valueOf(actor.getActorId()));
            branch.setUpdatedAt(LocalDateTime.now());
            branch = branchRepo.save(branch);

            auditHelperService.auditUpdates(branch, oldEntity, actor);

            return branchDtoMapper.mapToDetails(branch);

        } catch (Exception e) {
            throw failUploadLogo(HttpError.serverError(ms.get(MBranch.upload_branch_logo_unexpected_error_detail)));
        }
    }

    /**
     * Handles the removal of a branch logo.
     * Code Review: COMPLETED
     */
    @Transactional
    public BranchDetails removeLogo(@NotNull CurrentStaff actor, Long facilityId, @NotNull Long branchId) {
        checkAccess(actor, Permissions.BRANCH_EDIT, null, branchId, this::failRemoveLogo);

        // Fetch Branch
        BranchEntity branch = branchRepo.findById(branchId)
                .orElseThrow(() -> failRemoveLogo(HttpError.notFound(ms.get(MBranch.common_branch_not_found_detail))));

        // Make Sure Branch Belongs to Facility
        if (!branch.getFacilityId().equals(facilityId)) {
            throw failRemoveLogo(HttpError.forbidden(ms.get(MBranch.common_branch_facility_mismatch_detail)));
        }

        // Remove Logo if exists
        if (branch.getLogo() != null) {
            BranchEntity oldEntity = branch.clone();
            try {
                localFileStorageService.deleteFile(branch.getLogo());
            } catch (Exception e) {
                log.warn("Failed to delete old logo for branch {}: {}", branchId, e.getMessage());
            }
            branch.setLogo(null);
            branch.setUpdatedBy(Long.valueOf(actor.getActorId()));
            branch.setUpdatedAt(LocalDateTime.now());
            branch = branchRepo.save(branch);

            auditHelperService.auditUpdates(branch, oldEntity, actor);
        }

        return branchDtoMapper.mapToDetails(branch);
    }
    
    private HttpException failRemoveLogo(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.update_branch_failed_title), error);
    }

    /**
     * Wraps an HttpError for branch logo upload failure.
     * Code Review: COMPLETED
     */
    private HttpException failUploadLogo(HttpError error) {
        return HttpException.fromError(ms.get(MBranch.upload_branch_logo_failed_title), error);
    }
    //#endregion

}
