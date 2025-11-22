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

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class StaffMediaService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffConfig staffConfig;
    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final AppMessageSource ms;
    private final LocalFileStorageService localFileStorageService;
    private final StaffHelperService staffHelperService;
    private MediaConfig mediaConfig;

    @Transactional
    public StaffDetails updateProfilePicture(@NotNull CurrentStaff actor, @NotNull Long staffId, MultipartFile file) {

        checkPermissionIfNotSelf(staffId, actor);

        var mediaConfig = new MediaConfig(
                staffConfig.getProfilePictureMaxFileSize().toBytes(),
                staffConfig.getProfilePictureAllowedExtensions(),
                staffConfig.getProfilePictureStorageDir(),
                ms.get(MStaffMgmt.update_profile_picture_failed_title),
                ms.get(MStaffMgmt.remove_profile_picture_failed_title)
        );

        return updateStaffMedia(
                actor, staffId, file,
                StaffEntity::getProfilePictureUrl, StaffEntity::setProfilePictureUrl,
                mediaConfig
        );
    }

    // Check permission if the staffId is not the same as actor's id
    private void checkPermissionIfNotSelf(Long staffId, CurrentStaff actor) {
        if (!Objects.equals(staffId, actor.getId())) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }
    }

    @Transactional
    public StaffDetails updateRegistrationCertificate(
            @NotNull CurrentStaff actor,
            @NotNull Long staffId,
            MultipartFile file) {

        checkPermissionIfNotSelf(staffId, actor);

        return updateDoctorMedia(
                actor, staffId, file,
                DoctorEntity::getRegistrationCertificateUrl,
                DoctorEntity::setRegistrationCertificateUrl,
                new MediaConfig(
                        staffConfig.getRegistrationCertificateMaxFileSize().toBytes(),
                        staffConfig.getRegistrationCertificateAllowedExtensions(),
                        staffConfig.getRegistrationCertificateStorageDir(),
                        ms.get(MStaffMgmt.update_reg_certificate_failed_title),
                        ms.get(MStaffMgmt.remove_reg_certificate_failed_title)
                )
        );
    }

    @Transactional
    public StaffDetails updateDigitalSignature(
            @NotNull CurrentStaff actor,
            @NotNull Long staffId,
            MultipartFile file) {

        checkPermissionIfNotSelf(staffId, actor);

        return updateDoctorMedia(
                actor, staffId, file,
                DoctorEntity::getDigitalSignatureUrl,
                DoctorEntity::setDigitalSignatureUrl,
                new MediaConfig(
                        staffConfig.getDigitalSignatureMaxFileSize().toBytes(),
                        staffConfig.getDigitalSignatureAllowedExtensions(),
                        staffConfig.getDigitalSignatureStorageDir(),
                        ms.get(MStaffMgmt.update_digital_signature_failed_title),
                        ms.get(MStaffMgmt.remove_digital_signature_failed_title)
                )
        );
    }

    private StaffDetails updateStaffMedia(
            CurrentStaff actor,
            Long staffId,
            MultipartFile file,
            Function<StaffEntity, String> urlGetter,
            BiConsumer<StaffEntity, String> urlSetter,
            MediaConfig config) {

        StaffEntity staff = staffHelperService.findActiveByIdInScopeOrThrow(actor, staffId);

        ResEither<HttpError, String> fileResult = processFileOperation(
                file, urlGetter.apply(staff), config, staffId
        );

        if (fileResult.isError()) {
            String errorTitle = (file == null) ? config.removeFailedTitle() : config.updateFailedTitle();
            throw HttpException.fromError(errorTitle, fileResult.getError());
        }

        urlSetter.accept(staff, fileResult.getValue());
        staffRepo.saveAndFlush(staff);

        return staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
    }

    private StaffDetails updateDoctorMedia(
            CurrentStaff actor,
            Long staffId,
            MultipartFile file,
            Function<DoctorEntity, String> urlGetter,
            BiConsumer<DoctorEntity, String> urlSetter,
            MediaConfig config) {

        DoctorEntity doctor = doctorRepo.findById(staffId)
                .orElseThrow(() -> HttpException.notFound(ms.get(MStaffMgmt.doctor_not_found_details)));

        ResEither<HttpError, String> fileResult = processFileOperation(
                file, urlGetter.apply(doctor), config, staffId
        );

        if (fileResult.isError()) {
            String errorTitle = (file == null) ? config.removeFailedTitle() : config.updateFailedTitle();
            throw HttpException.fromError(errorTitle, fileResult.getError());
        }

        urlSetter.accept(doctor, fileResult.getValue());
        doctorRepo.saveAndFlush(doctor);

        return staffDetailHelper.buildStaffDetailsFromId(doctor.getStaffId());
    }

    private ResEither<HttpError, String> processFileOperation(
            MultipartFile file,
            String existingUrl,
            MediaConfig config,
            Long staffId) {

        try {
            if (file == null) {
                return handleFileDeletion(existingUrl, staffId);
            }

            ResEither<HttpError, Void> validationResult = validateFile(file, config);
            if (validationResult.isError()) {
                return ResEither.error(validationResult.getError());
            }

            SaveFileRes saveResult = localFileStorageService.saveFile(file, config.storageDir());

            if (existingUrl != null) {
                boolean deleted = localFileStorageService.deleteFile(existingUrl);
                if (!deleted) {
                    log.warn("Failed to delete old file after upload: staffId={}, path={}", staffId, existingUrl);
                }
            }

            return ResEither.value(saveResult.getRelativeURL());

        } catch (IOException e) {
            log.error("File operation failed: staffId={}", staffId, e);
            return ResEither.error(HttpError.serverError(ms.get(MError.upload_file_file_save_failed)));
        }
    }

    private ResEither<HttpError, String> handleFileDeletion(String existingUrl, Long staffId) {
        if (existingUrl != null) {
            boolean deleted = localFileStorageService.deleteFile(existingUrl);
            if (!deleted) {
                log.warn("Failed to delete file: staffId={}, path={}", staffId, existingUrl);
            }
        }
        return ResEither.value(null);
    }

    private ResEither<HttpError, Void> validateFile(MultipartFile file, MediaConfig config) {
        if (file.isEmpty()) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.upload_file_file_required)));
        }

        String extension = StringUtils.trimToNull(
                FilenameUtils.getExtension(file.getOriginalFilename())
        );

        if (extension == null || !config.allowedExtensions().contains(extension.toLowerCase())) {
            String allowedExtStr = String.join(", ", config.allowedExtensions());
            String errorMsg = ms.get(MError.upload_file_file_extension_not_allowed, extension, allowedExtStr);
            return ResEither.error(HttpError.badRequest(errorMsg));
        }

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

    private record MediaConfig(
            long maxFileSizeBytes,
            LinkedHashSet<String> allowedExtensions,
            String storageDir,
            String updateFailedTitle,
            String removeFailedTitle
    ) {
    }
}