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
import sentia.aryamba.clinic_mgmt.config.FacilityConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MFacility;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.UpsertFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Facility Update Operations
 * - Update
 * - Upload Logo
 * - Remove Logo
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class FacilityUpdateService {

    private final FacilityRepo facilityRepo;
    private final FacilityConfig facilityConfig;
    private final LocalFileStorageService localFileStorageService;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityDtoMapper facilityDtoMapper;

    //#region Update Facility

    /**
     * Entry point for updating an existing facility.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails updateFacility(@NotNull CurrentStaff actor, @NotNull @Valid UpsertFacilityReq req) {
        checkAccess(actor, Permissions.FACILITY_SETTINGS_EDIT, req.getFacilityId(), this::failUpdateFacility);

        StringTrimmer.trimAllStringsToNull(req);

        FacilityEntity existingFacility = facilityRepo.findById(req.getFacilityId()).orElse(null);
        if (existingFacility == null) {
            throw failUpdateFacility(HttpError.notFound(ms.get(MFacility.common_facility_not_found_detail)));
        }

        FacilityEntity oldEntity = existingFacility.clone();
        FacilityEntity updatedEntity = prepareAndPersist(existingFacility, req, actor);

        auditHelperService.auditUpdates(updatedEntity, oldEntity, actor);

        return facilityDtoMapper.mapToDetails(updatedEntity);
    }

    /**
     * Wraps an HttpError for facility update failure.
     * Code Review: COMPLETED
     */
    private HttpException failUpdateFacility(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.update_facility_failed_title), error);
    }
    //#endregion

    //#region Update Helpers

    /**
     * Checks permission and resource ownership.
     * Code Review: COMPLETED
     */
    private void checkAccess(CurrentStaff actor, String permission, Long facilityId, Function<HttpError, HttpException> errorFn) {
        if (!actor.isSuperAdmin()) {
            staffAccessService.checkPermission(actor, permission);
            if (facilityId != null && !facilityId.equals(actor.getFacilityId())) {
                throw errorFn.apply(HttpError.forbidden(ms.get(MFacility.common_facility_update_access_denied_detail)));
            }
        }
    }

    /**
     * Prepares the facility entity with request data and handles persistence.
     * Code Review: COMPLETED
     */
    private FacilityEntity prepareAndPersist(FacilityEntity entity, UpsertFacilityReq req, CurrentStaff actor) {
        entity.setUpdatedBy(Long.valueOf(actor.getActorId()));
        entity.setUpdatedAt(LocalDateTime.now());

        entity.setType(req.getType());
        entity.setName(req.getName());
        entity.setBrandName(req.getBrandName());
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLandmark(req.getAddressLandmark());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setPincode(req.getPincode());
        entity.setCountry(req.getCountry());
        entity.setContactNumber(req.getContactNumber());
        entity.setWebsite(req.getWebsite());
        entity.setEmail(req.getEmail());
        entity.setAbbrevation(req.getAbbrevation());
        entity.setPrintableName(req.getPrintableName());
        entity.setTeleconsultationPhone(req.getTeleconsultationPhone());

        return facilityRepo.save(entity);
    }
    //#endregion

    //#region Upload Logo

    /**
     * Handles the upload and storage of a facility logo image.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails uploadLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId, @NotNull MultipartFile file) {
        checkAccess(actor, Permissions.FACILITY_SETTINGS_EDIT, facilityId, this::failUploadLogo);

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
                    log.warn("Failed to delete old logo for facility while uploading {}: {}", facilityId, e.getMessage());
                }
            }

            // Update Facility Entity
            facility.setLogo(saveFileRes.getRelativeURL());
            facility.setUpdatedBy(Long.valueOf(actor.getActorId()));
            facility.setUpdatedAt(LocalDateTime.now());
            facility = facilityRepo.save(facility);

            auditHelperService.auditUpdates(facility, oldEntity, actor);

            return facilityDtoMapper.mapToDetails(facility);

        } catch (Exception e) {
            log.error("Unexpected error during facility logo upload", e);
            throw failUploadLogo(HttpError.serverError(ms.get(MFacility.upload_facility_logo_unexpected_error_detail)));
        }
    }

    /**
     * Wraps an HttpError for facility logo upload failure.
     * Code Review: COMPLETED
     */
    private HttpException failUploadLogo(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.upload_facility_logo_failed_title), error);
    }
    //#endregion

    //#region Remove Logo

    /**
     * Handles the removal of a facility logo.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails removeLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId) {
        checkAccess(actor, Permissions.FACILITY_SETTINGS_EDIT, facilityId, this::failRemoveLogo);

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

        return facilityDtoMapper.mapToDetails(facility);
    }

    /**
     * Wraps an HttpError for facility logo removal failure.
     * Code Review: COMPLETED
     */
    private HttpException failRemoveLogo(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.remove_facility_logo_failed_title), error);
    }
    //#endregion
}
