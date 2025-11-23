package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Service for managing staff media files including profile pictures,
 * registration certificates, and digital signatures.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class StaffMediaService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffConfig staffConfig;
    private final StaffAccessService staffAccessService;
    private final StaffDetailsHelper staffDetailsHelper;
    private final AppMessageSource ms;
    private final LocalFileStorageService localFileStorageService;
    private final StaffHelperService staffHelperService;

    //#region Profile Picture Management

    /**
     * Updates or removes a staff member's profile picture.
     *
     * @param actor   The current user performing the action
     * @param staffId The ID of the staff member whose profile picture is being updated
     * @param file    The new profile picture file, or null to remove the existing picture
     * @return Updated staff details
     * @throws HttpException if the operation fails
     */
    @Transactional
    public StaffDetails updateProfilePicture(@NotNull CurrentStaff actor, @NotNull Long staffId, MultipartFile file) {
        // Check permissions if updating another staff member's profile
        checkPermissionIfNotSelf(staffId, actor);

        // Prepare media configuration for profile picture
        MediaConfig mediaConfig = new MediaConfig(
                staffConfig.getProfilePictureMaxFileSize().toBytes(),
                staffConfig.getProfilePictureAllowedExtensions(),
                staffConfig.getProfilePictureStorageDir(),
                ms.get(MStaffMgmt.update_profile_picture_failed_title),
                ms.get(MStaffMgmt.remove_profile_picture_failed_title)
        );

        // Update staff media using the common update flow
        return updateStaffMedia(
                actor, staffId, file,
                StaffEntity::getProfilePictureUrl,
                StaffEntity::setProfilePictureUrl,
                mediaConfig
        );
    }

    //#endregion


    //#region Doctor-Specific Media Management

    /**
     * Updates or removes a doctor's registration certificate.
     *
     * @param actor   The current user performing the action
     * @param staffId The ID of the doctor whose certificate is being updated
     * @param file    The new certificate file, or null to remove the existing certificate
     * @return Updated staff details
     * @throws HttpException if the operation fails or staff is not a doctor
     */
    @Transactional
    public StaffDetails updateRegistrationCertificate(
            @NotNull CurrentStaff actor,
            @NotNull Long staffId,
            MultipartFile file) {

        // Check permissions if updating another staff member's certificate
        checkPermissionIfNotSelf(staffId, actor);

        // Prepare media configuration for registration certificate
        MediaConfig mediaConfig = new MediaConfig(
                staffConfig.getRegistrationCertificateMaxFileSize().toBytes(),
                staffConfig.getRegistrationCertificateAllowedExtensions(),
                staffConfig.getRegistrationCertificateStorageDir(),
                ms.get(MStaffMgmt.update_reg_certificate_failed_title),
                ms.get(MStaffMgmt.remove_reg_certificate_failed_title)
        );

        // Update doctor media using the common update flow
        return updateDoctorMedia(
                actor, staffId, file,
                DoctorEntity::getRegistrationCertificateUrl,
                DoctorEntity::setRegistrationCertificateUrl,
                mediaConfig
        );
    }

    /**
     * Updates or removes a doctor's digital signature.
     *
     * @param actor   The current user performing the action
     * @param staffId The ID of the doctor whose signature is being updated
     * @param file    The new signature file, or null to remove the existing signature
     * @return Updated staff details
     * @throws HttpException if the operation fails or staff is not a doctor
     */
    @Transactional
    public StaffDetails updateDigitalSignature(
            @NotNull CurrentStaff actor,
            @NotNull Long staffId,
            MultipartFile file) {

        // Check permissions if updating another staff member's signature
        checkPermissionIfNotSelf(staffId, actor);

        // Prepare media configuration for digital signature
        MediaConfig mediaConfig = new MediaConfig(
                staffConfig.getDigitalSignatureMaxFileSize().toBytes(),
                staffConfig.getDigitalSignatureAllowedExtensions(),
                staffConfig.getDigitalSignatureStorageDir(),
                ms.get(MStaffMgmt.update_digital_signature_failed_title),
                ms.get(MStaffMgmt.remove_digital_signature_failed_title)
        );

        // Update doctor media using the common update flow
        return updateDoctorMedia(
                actor, staffId, file,
                DoctorEntity::getDigitalSignatureUrl,
                DoctorEntity::setDigitalSignatureUrl,
                mediaConfig
        );
    }

    //#endregion


    //#region Core Update Logic

    /**
     * Common method to update staff-related media files.
     * Handles file validation, storage, and database updates.
     */
    private StaffDetails updateStaffMedia(
            CurrentStaff actor,
            Long staffId,
            MultipartFile file,
            Function<StaffEntity, String> urlGetter,
            BiConsumer<StaffEntity, String> urlSetter,
            MediaConfig config) {

        // Fetch the staff entity
        StaffEntity staff = staffHelperService.findActiveByIdInScopeOrThrow(actor, staffId);

        // Process file upload or deletion
        ResEither<HttpError, String> fileResult = processFileOperation(
                file, urlGetter.apply(staff), config, staffId
        );

        // Handle errors from file operation
        if (fileResult.isError()) {
            String errorTitle = (file == null) ? config.removeFailedTitle() : config.updateFailedTitle();
            throw HttpException.fromError(errorTitle, fileResult.getError());
        }

        // Update the entity with new file URL
        urlSetter.accept(staff, fileResult.getValue());
        staffRepo.saveAndFlush(staff);

        log.info("Staff media updated: staffId={}, mediaType={}, actorId={}",
                staffId, config.storageDir(), actor.getId());

        // Return updated staff details
        return staffDetailsHelper.buildStaffDetailsFromId(staff.getStaffId());
    }

    /**
     * Common method to update doctor-specific media files.
     * Handles file validation, storage, and database updates.
     */
    private StaffDetails updateDoctorMedia(
            CurrentStaff actor,
            Long staffId,
            MultipartFile file,
            Function<DoctorEntity, String> urlGetter,
            BiConsumer<DoctorEntity, String> urlSetter,
            MediaConfig config) {

        // Fetch the doctor entity
        DoctorEntity doctor = doctorRepo.findById(staffId)
                .orElseThrow(() -> HttpException.notFound(ms.get(MStaffMgmt.doctor_not_found_details)));

        // Process file upload or deletion
        ResEither<HttpError, String> fileResult = processFileOperation(
                file, urlGetter.apply(doctor), config, staffId
        );

        // Handle errors from file operation
        if (fileResult.isError()) {
            String errorTitle = (file == null) ? config.removeFailedTitle() : config.updateFailedTitle();
            throw HttpException.fromError(errorTitle, fileResult.getError());
        }

        // Update the entity with new file URL
        urlSetter.accept(doctor, fileResult.getValue());
        doctorRepo.saveAndFlush(doctor);

        log.info("Doctor media updated: staffId={}, mediaType={}, actorId={}",
                staffId, config.storageDir(), actor.getId());

        // Return updated staff details
        return staffDetailsHelper.buildStaffDetailsFromId(doctor.getStaffId());
    }

    //#endregion


    //#region File Operations

    /**
     * Processes file upload or deletion operations.
     * Handles validation, storage, and cleanup of old files.
     */
    private ResEither<HttpError, String> processFileOperation(
            MultipartFile file,
            String existingUrl,
            MediaConfig config,
            Long staffId) {

        try {
            // Handle file deletion if file is null
            if (file == null) {
                return handleFileDeletion(existingUrl, staffId);
            }

            // Validate the uploaded file
            ResEither<HttpError, Void> validationResult = validateFile(file, config);
            if (validationResult.isError()) {
                return ResEither.error(validationResult.getError());
            }

            // Save the new file
            SaveFileRes saveResult = localFileStorageService.saveFile(file, config.storageDir());

            // Delete the old file if it exists
            if (existingUrl != null) {
                boolean deleted = localFileStorageService.deleteFile(existingUrl);
                if (!deleted) {
                    log.warn("Failed to delete old file after upload: staffId={}, path={}", staffId, existingUrl);
                }
            }

            // Return the new file URL
            return ResEither.value(saveResult.getRelativeURL());

        } catch (IOException e) {
            log.error("File operation failed: staffId={}", staffId, e);
            return ResEither.error(HttpError.serverError(ms.get(MError.upload_file_file_save_failed)));
        }
    }

    /**
     * Handles deletion of an existing file.
     */
    private ResEither<HttpError, String> handleFileDeletion(String existingUrl, Long staffId) {
        if (existingUrl != null) {
            boolean deleted = localFileStorageService.deleteFile(existingUrl);
            if (!deleted) {
                log.warn("Failed to delete file: staffId={}, path={}", staffId, existingUrl);
            }
        }
        return ResEither.value(null);
    }

    //#endregion


    //#region Validation

    /**
     * Validates uploaded file for emptiness, extension, and size.
     */
    private ResEither<HttpError, Void> validateFile(MultipartFile file, MediaConfig config) {
        // Check if file is empty
        if (file.isEmpty()) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.upload_file_file_required)));
        }

        // Extract and validate file extension
        String extension = StringUtils.trimToNull(
                FilenameUtils.getExtension(file.getOriginalFilename())
        );

        if (extension == null || !config.allowedExtensions().contains(extension.toLowerCase())) {
            String allowedExtStr = String.join(", ", config.allowedExtensions());
            String errorMsg = ms.get(MError.upload_file_file_extension_not_allowed, extension, allowedExtStr);
            return ResEither.error(HttpError.badRequest(errorMsg));
        }

        // Validate file size
        if (file.getSize() > config.maxFileSizeBytes()) {
            String errorMsg = ms.get(
                    MError.upload_file_file_size_exceeded,
                    FileSizeUtils.bytesToHumanReadable(file.getSize()),
                    FileSizeUtils.bytesToHumanReadable(config.maxFileSizeBytes())
            );
            return ResEither.error(HttpError.badRequest(errorMsg));
        }

        return ResEither.value(null);
    }

    //#endregion


    //#region Helpers

    /**
     * Checks if the actor has permission to modify the staff member's data.
     * Permission check is skipped if actor is modifying their own data.
     */
    private void checkPermissionIfNotSelf(Long staffId, CurrentStaff actor) {
        if (!Objects.equals(staffId, actor.getId())) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }
    }

    /**
     * Configuration holder for media file operations.
     * Contains validation rules and storage settings.
     */
    private record MediaConfig(
            long maxFileSizeBytes,
            LinkedHashSet<String> allowedExtensions,
            String storageDir,
            String updateFailedTitle,
            String removeFailedTitle
    ) {
    }

    //#endregion
}