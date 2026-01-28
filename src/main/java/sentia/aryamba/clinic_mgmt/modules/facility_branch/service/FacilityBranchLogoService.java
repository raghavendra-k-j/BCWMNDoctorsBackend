package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.FacilityConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.config.BranchConfig;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityDetailsHelper;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.io.IOException;
import java.util.LinkedHashSet;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class FacilityBranchLogoService {

    private final BranchConfig facilityConfig;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final LocalFileStorageService localFileStorageService;
    private final FacilityBranchDetailHelper facilityDetailsHelper;
    private final FacilityBranchHelperService facilityHelper;
    private final AppMessageSource ms;
    private final FacilityBranchRepository facilityRepo;

    //#region Update Logo

    /**
     * Updates or removes a facility's logo.
     * Requires FACILITY_SETTINGS_EDIT permission.
     *
     * @param actor      The current user performing the action
     * @param facilityId The ID of the facility whose logo is being updated
     * @param file       The new logo file, or null to remove the existing logo
     * @return Updated facility details
     * @throws HttpException if the operation fails
     */
    @Transactional
    public FacilityBranchDetails updateLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId,@NotNull Long branchId, MultipartFile file) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.BRANCH_EDIT);

        // Perform the logo update operation
        var resEither = doUpdateLogo(actor, facilityId,branchId, file);
        if (resEither.isError()) {
            String errorTitle = (file == null) ? ms.get(MBranch.remove_logo_failed_title) : ms.get(MBranch.update_logo_failed_title);
            throw HttpException.fromError(errorTitle, resEither.getError());
        }

        // Build and return updated facility details
        FacilityBranch facilityEntity = resEither.getValue();
        return facilityDetailsHelper.buildBranchDetailsFromEntity(facilityEntity);
    }

    /**
     * Core logic for updating facility logo.
     */
    private ResEither<HttpError, FacilityBranch> doUpdateLogo(CurrentStaff actor, Long facilityId,Long branchId, MultipartFile file) {
        // Fetch existing facility entity
        FacilityBranch facility = facilityHelper.findActiveByIdInScopeOrThrow(actor, facilityId,branchId);

        // Clone entity for audit trail
        FacilityBranch oldFacility = facility.clone();

        // Process file upload or deletion
        ResEither<HttpError, String> fileResult = processFileOperation(file, facility.getBranchLogo(), facilityId);
        if (fileResult.isError()) {
            return ResEither.error(fileResult.getError());
        }

        // Update the entity with new logo URL
        facility.setBranchLogo(fileResult.getValue());
        facility.setUpdatedBy(actor.getId());;

        // Persist changes
        facility = facilityRepo.saveAndFlush(facility);

        // Audit logo changes
        auditHelperService.auditUpdates(facility, oldFacility, actor);

        log.info("Facility logo updated: facilityId={}, actorId={}", facilityId, actor.getId());

        return ResEither.value(facility);
    }

    //#endregion


    //#region File Operations

    /**
     * Processes file upload or deletion operations.
     * Handles validation, storage, and cleanup of old files.
     */
    private ResEither<HttpError, String> processFileOperation(MultipartFile file, String existingUrl, Long facilityId) {
        try {
            // Handle file deletion if file is null
            if (file == null) {
                return handleFileDeletion(existingUrl, facilityId);
            }

            // Validate the uploaded file
            ResEither<HttpError, Void> validationResult = validateFile(file);
            if (validationResult.isError()) {
                return ResEither.error(validationResult.getError());
            }

            // Save the new file
            SaveFileRes saveResult = localFileStorageService.saveFile(file, facilityConfig.getLogoStorageDir());

            // Delete the old file if it exists
            if (existingUrl != null) {
                boolean deleted = localFileStorageService.deleteFile(existingUrl);
                if (!deleted) {
                    log.warn("Failed to delete old logo after upload: facilityId={}, path={}", facilityId, existingUrl);
                }
            }

            // Return the new file URL
            return ResEither.value(saveResult.getRelativeURL());

        } catch (IOException e) {
            log.error("File operation failed: facilityId={}", facilityId, e);
            return ResEither.error(HttpError.serverError(ms.get(MError.upload_file_file_save_failed)));
        }
    }

    /**
     * Handles deletion of an existing logo file.
     */
    private ResEither<HttpError, String> handleFileDeletion(String existingUrl, Long facilityId) {
        if (existingUrl != null) {
            boolean deleted = localFileStorageService.deleteFile(existingUrl);
            if (!deleted) {
                log.warn("Failed to delete logo: facilityId={}, path={}", facilityId, existingUrl);
            }
        }
        return ResEither.value(null);
    }

    //#endregion


    //#region Validation

    /**
     * Validates uploaded file for emptiness, extension, and size.
     */
    private ResEither<HttpError, Void> validateFile(MultipartFile file) {
        // Check if file is empty
        if (file.isEmpty()) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.upload_file_file_required)));
        }

        // Extract and validate file extension
        String extension = StringUtils.trimToNull(FilenameUtils.getExtension(file.getOriginalFilename()));
        LinkedHashSet<String> allowedExtensions = facilityConfig.getLogoAllowedExtensions();

        if (extension == null || !allowedExtensions.contains(extension.toLowerCase())) {
            String allowedExtStr = String.join(", ", allowedExtensions);
            String errorMsg = ms.get(MError.upload_file_file_extension_not_allowed, extension, allowedExtStr);
            return ResEither.error(HttpError.badRequest(errorMsg));
        }

        // Validate file size
        long maxFileSize = facilityConfig.getLogoMaxFileSize().toBytes();
        if (file.getSize() > maxFileSize) {
            String errorMsg = ms.get(MError.upload_file_file_size_exceeded, FileSizeUtils.bytesToHumanReadable(file.getSize()), FileSizeUtils.bytesToHumanReadable(maxFileSize));
            return ResEither.error(HttpError.badRequest(errorMsg));
        }

        return ResEither.value(null);
    }

    //#endregion
}
