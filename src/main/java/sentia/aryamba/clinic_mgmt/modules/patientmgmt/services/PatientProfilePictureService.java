package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.io.IOException;
import java.util.LinkedHashSet;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class PatientProfilePictureService {

    private final PatientRepo patientRepo;
    private final PatientHelperService patientHelperService;
    private final PatientDetailHelper patientDetailHelper;
    private final PatientConfig patientConfig;
    private final StaffAccessService staffAccessService;
    private final LocalFileStorageService localFileStorageService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;

    @Transactional
    public PatientDetails updateProfilePicture(@NotNull CurrentStaff actor, @NotNull Long patientId, MultipartFile file) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);

        // Fetch patient
        PatientEntity patient = patientHelperService.findActiveByIdInScopeOrThrow(actor, patientId);

        // Clone old entity for audit
        PatientEntity oldPatient = patient.clone();

        // Process file upload/deletion
        String newProfilePictureUrl = processFileUpload(file, patient.getProfilePictureUrl(), patientId);

        // Update and save
        patient.setProfilePictureUrl(newProfilePictureUrl);
        patient.setUpdatedBy(actor.getId());
        patient = patientRepo.saveAndFlush(patient);

        // Audit changes
        auditHelperService.auditUpdates(patient, oldPatient, actor);

        return patientDetailHelper.buildPatientDetailsFromId(patient.getPatientId());
    }

    private String processFileUpload(MultipartFile file, String existingUrl, Long patientId) {
        try {
            // Handle deletion
            if (file == null) {
                if (existingUrl != null) {
                    boolean isDeleted = localFileStorageService.deleteFile(existingUrl);
                    if (!isDeleted) {
                        log.warn("Failed to delete existing file for patientId: {} at path: {}", patientId, existingUrl);
                    }
                }
                return null;
            }

            // Validate file
            validateFile(file, patientConfig.getProfilePictureMaxFileSize().toBytes(), patientConfig.getProfilePictureAllowedExtensions());

            // Save new file
            SaveFileRes saveFileRes = localFileStorageService.saveFile(file, patientConfig.getProfilePictureStorageDir());

            // Delete old file if exists
            if (existingUrl != null) {
                boolean isDeleted = localFileStorageService.deleteFile(existingUrl);
                if (!isDeleted) {
                    log.warn("Failed to remove old file after uploading new one for patientId: {} at path: {}", patientId, existingUrl);
                }
            }

            return saveFileRes.getRelativeURL();

        } catch (IOException e) {
            log.error("Failed to save file for patientId: {}", patientId, e);
            throw HttpException.serverError(ms.get(MError.upload_file_file_save_failed));
        }
    }

    private void validateFile(MultipartFile file, long maxFileSize, LinkedHashSet<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw HttpException.badRequest(ms.get(MError.upload_file_file_required));
        }

        String fileExtension = StringUtils.trimToNull(FilenameUtils.getExtension(file.getOriginalFilename()));
        if (fileExtension == null || !allowedExtensions.contains(fileExtension.toLowerCase())) {
            String allowedExtStr = String.join(", ", allowedExtensions);
            throw HttpException.badRequest(ms.get(MError.upload_file_file_extension_not_allowed, fileExtension, allowedExtStr));
        }

        if (file.getSize() > maxFileSize) {
            String readableMaxSize = FileSizeUtils.bytesToHumanReadable(maxFileSize);
            String readableFileSize = FileSizeUtils.bytesToHumanReadable(file.getSize());
            throw HttpException.badRequest(ms.get(MError.upload_file_file_size_exceeded, readableFileSize, readableMaxSize));
        }
    }


    public String addProfilePicture(@NotNull CurrentStaff actor, MultipartFile file) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);

        // Fetch patient
//        PatientEntity patient = patientHelperService.findActiveByIdInScopeOrThrow(actor, patientId);

        // Clone old entity for audit
//        PatientEntity oldPatient = patient.clone();

        // Process file upload/deletion
        String newProfilePictureUrl = processFileUploadForAddProfilePic(file);


        return newProfilePictureUrl;
    }


    private String processFileUploadForAddProfilePic(MultipartFile file) {
        try {
            // Handle deletion
            if (file == null) {
                return null;
            }

            // Validate file
            validateFile(file, patientConfig.getProfilePictureMaxFileSize().toBytes(), patientConfig.getProfilePictureAllowedExtensions());

            // Save new file
            SaveFileRes saveFileRes = localFileStorageService.saveFile(file, patientConfig.getProfilePictureStorageDir());

            return saveFileRes.getRelativeURL();

        } catch (IOException e) {
            log.error("Failed to save file for patientId: {}", e);
            throw HttpException.serverError(ms.get(MError.upload_file_file_save_failed));
        }
    }
}