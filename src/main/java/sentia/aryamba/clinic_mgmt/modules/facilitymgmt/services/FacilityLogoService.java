package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.FacilityConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MFacility;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

/**
 * Service for Facility Logo Operations.
 * Handles Logo Upload and Removal.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class FacilityLogoService {

    private final FacilityRepo facilityRepo;
    private final FacilityConfig facilityConfig;
    private final LocalFileStorageService localFileStorageService;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityDetailsHelper facilityDetailsHelper;

    /**
     * Handles the upload and storage of a facility logo image.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails uploadLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId, @NotNull MultipartFile file) {
        // Permission Check
        if (!actor.isSuperAdmin()) {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);
        }

        // Fetch Facility
        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> failUploadLogo(HttpError.notFound(ms.get(MFacility.common_facility_not_found_detail))));

        // Validate File Size
        long maxSizeBytes = facilityConfig.getLogoMaxFileSize().toBytes();
        if (file.getSize() > maxSizeBytes) {
            String formattedSize = FileSizeUtils.bytesToHumanReadable(maxSizeBytes);
            String detail = ms.get(MFacility.upload_facility_logo_file_size, formattedSize);
            throw failUploadLogo(HttpError.badRequest(detail));
        }

        // Validate File Extension
        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        if (ext == null) ext = "";
        ext = ext.toLowerCase();
        if (!facilityConfig.getLogoAllowedExtensions().contains(ext)) {
            String formattedExtensions = String.join(", ", facilityConfig.getLogoAllowedExtensions());
            String detail = ms.get(MFacility.upload_facility_logo_file_type, formattedExtensions);
            throw failUploadLogo(HttpError.badRequest(detail));
        }

        // Save File & Update Entity
        try {
            SaveFileRes saveFileRes = localFileStorageService.saveFile(file, facilityConfig.getLogoStorageDir());
            FacilityEntity oldEntity = facility.clone();

            // Cleanup old logo if it exists
            if (facility.getLogo() != null) {
                try {
                    localFileStorageService.deleteFile(facility.getLogo());
                } catch (Exception e) {
                    log.warn("Failed to delete old logo for facility {}: {}", facilityId, e.getMessage());
                }
            }


            // Update Facility Entity
            facility.setLogo(saveFileRes.getRelativeURL());
            facility.setUpdatedBy(Long.valueOf(actor.getActorId()));
            facility.setUpdatedAt(LocalDateTime.now());
            facility = facilityRepo.save(facility);

            auditHelperService.auditUpdates(facility, oldEntity, actor);

            return facilityDetailsHelper.buildFacilityDetailsFromEntity(facility);

        } catch (Exception e) {
            log.error("Unexpected error during facility logo upload", e);
            throw failUploadLogo(HttpError.serverError(ms.get(MFacility.upload_facility_logo_unexpected_error_detail)));
        }
    }

    /**
     * Handles the removal of a facility logo.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails removeLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId) {
        // Permission Check
        if (!actor.isSuperAdmin()) {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);
        }

        // Fetch Facility
        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> failRemoveLogo(HttpError.notFound(ms.get(MFacility.common_facility_not_found_detail))));

        // Remove Logo if exists
        if (facility.getLogo() != null) {
            FacilityEntity oldEntity = facility.clone();
            try {
                localFileStorageService.deleteFile(facility.getLogo());
            } catch (Exception e) {
                log.warn("Failed to delete old logo for facility {}: {}", facilityId, e.getMessage());
            }
            facility.setLogo(null);
            facility.setUpdatedBy(Long.valueOf(actor.getActorId()));
            facility.setUpdatedAt(LocalDateTime.now());
            facility = facilityRepo.save(facility);

            auditHelperService.auditUpdates(facility, oldEntity, actor);
        }


        return facilityDetailsHelper.buildFacilityDetailsFromEntity(facility);
    }

    private HttpException failUploadLogo(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.upload_facility_logo_failed_title), error);
    }

    private HttpException failRemoveLogo(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.remove_facility_logo_failed_title), error);
    }
}