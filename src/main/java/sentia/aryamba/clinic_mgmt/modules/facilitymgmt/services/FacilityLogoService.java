package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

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
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.io.IOException;
import java.util.LinkedHashSet;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class FacilityLogoService {

    private final FacilityConfig facilityConfig;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final LocalFileStorageService localFileStorageService;
    private final FacilityDetailsHelper facilityDetailsHelper;
    private final FacilityHelper facilityHelper;
    private final AppMessageSource ms;
    private final FacilityRepo facilityRepo;

    @Transactional
    public FacilityDetails updateLogo(@NotNull CurrentStaff actor, @NotNull Long facilityId, MultipartFile file) {
        staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);

        FacilityEntity facility = facilityHelper.findByIdAndScopeOrThrow(actor, facilityId);
        FacilityEntity oldEntity = facility.clone();
        String newLogoUrl = processFileUpload(file, facility.getLogoUrl(), facilityId);

        facility.setLogoUrl(newLogoUrl);
        facility.setUpdatedBy(actor.getId());
        facility = facilityRepo.saveAndFlush(facility);

        auditHelperService.auditUpdates(facility, oldEntity, actor);

        return facilityDetailsHelper.buildFacilityDetailsFromEntity(facility);
    }

    private String processFileUpload(MultipartFile file, String existingUrl, Long facilityId) {
        try {
            if (file == null) {
                if (existingUrl != null) {
                    boolean deleted = localFileStorageService.deleteFile(existingUrl);
                    if (!deleted) {
                        log.warn("Failed to delete existing facility logo for facility {} at {}", facilityId, existingUrl);
                    }
                }
                return null;
            }

            long maxFileSize = facilityConfig.getLogoMaxFileSize().toBytes();
            LinkedHashSet<String> allowedExt = facilityConfig.getLogoAllowedExtensions();
            validateFile(file, maxFileSize, allowedExt);

            SaveFileRes saveRes = localFileStorageService.saveFile(file, facilityConfig.getLogoStorageDir());

            if (existingUrl != null) {
                boolean deleted = localFileStorageService.deleteFile(existingUrl);
                if (!deleted) {
                    log.warn("Failed to delete old facility logo for facility {} at {}", facilityId, existingUrl);
                }
            }

            return saveRes.getRelativeURL();

        } catch (IOException e) {
            log.error("Failed to save facility logo for facilityId {}", facilityId, e);
            throw HttpException.serverError(ms.get(MError.upload_file_file_save_failed));
        }
    }

    private void validateFile(MultipartFile file, long maxFileSize, LinkedHashSet<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw HttpException.badRequest(ms.get(MError.upload_file_file_required));
        }

        String ext = StringUtils.trimToNull(FilenameUtils.getExtension(file.getOriginalFilename()));
        if (ext == null || !allowedExtensions.contains(ext.toLowerCase())) {
            String allowed = String.join(", ", allowedExtensions);
            throw HttpException.badRequest(ms.get(MError.upload_file_file_extension_not_allowed, ext, allowed));
        }

        if (file.getSize() > maxFileSize) {
            String readableMax = FileSizeUtils.bytesToHumanReadable(maxFileSize);
            String readableFile = FileSizeUtils.bytesToHumanReadable(file.getSize());
            throw HttpException.badRequest(ms.get(MError.upload_file_file_size_exceeded, readableFile, readableMax));
        }
    }
}
