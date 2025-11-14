package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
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
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.io.IOException;
import java.util.LinkedHashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffMediaService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffConfig staffConfig;
    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final AppMessageSource ms;
    private final LocalFileStorageService localFileStorageService;

    //region Profile Picture

    @Transactional
    public StaffDetails updateProfilePicture(CurrentStaff actor, Long staffId, MultipartFile file) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(staffId, "staffId must not be null");

        var resEither = doUpdateProfilePicture(actor, staffId, file);

        return unwrapOrThrow(resEither, file,
                ms.get(MStaffMgmt.update_profile_picture_failed_title),
                ms.get(MStaffMgmt.remove_profile_picture_failed_title)
        );
    }

    private ResEither<HttpError, StaffDetails> doUpdateProfilePicture(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Fetch Staff
        ResEither<HttpError, StaffEntity> fetchRes = fetchStaff(actor, staffId);
        if (fetchRes.isError()) {
            return ResEither.error(fetchRes.getError());
        }
        StaffEntity staff = fetchRes.getValue();

        // Process File Upload/Deletion
        ResEither<HttpError, String> fileRes = processFileUpload(
                file,
                staff.getProfilePictureUrl(),
                staffConfig.getProfilePictureMaxFileSize().toBytes(),
                staffConfig.getProfilePictureAllowedExtensions(),
                staffConfig.getProfilePictureStorageDir(),
                staffId
        );
        if (fileRes.isError()) {
            return ResEither.error(fileRes.getError());
        }

        // Update and Save Entity
        staff.setProfilePictureUrl(fileRes.getValue());
        staff = staffRepo.saveAndFlush(staff);

        // Prepare Response
        StaffDetails staffDetails = staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
        return ResEither.value(staffDetails);
    }

    //endregion

    //region Registration Certificate (Doctor Only)

    @Transactional
    public StaffDetails updateRegistrationCertificate(CurrentStaff actor, Long staffId, MultipartFile file) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(staffId, "staffId must not be null");

        var resEither = doUpdateRegistrationCertificate(actor, staffId, file);

        return unwrapOrThrow(resEither, file,
                ms.get(MStaffMgmt.update_reg_certificate_failed_title),
                ms.get(MStaffMgmt.remove_reg_certificate_failed_title)
        );
    }

    private ResEither<HttpError, StaffDetails> doUpdateRegistrationCertificate(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Fetch Doctor
        ResEither<HttpError, DoctorEntity> fetchRes = fetchDoctor(actor, staffId);
        if (fetchRes.isError()) {
            return ResEither.error(fetchRes.getError());
        }
        DoctorEntity doctor = fetchRes.getValue();

        // Process File Upload/Deletion
        ResEither<HttpError, String> fileRes = processFileUpload(
                file,
                doctor.getRegistrationCertificateUrl(),
                staffConfig.getRegistrationCertificateMaxFileSize().toBytes(),
                staffConfig.getRegistrationCertificateAllowedExtensions(),
                staffConfig.getRegistrationCertificateStorageDir(),
                staffId
        );
        if (fileRes.isError()) {
            return ResEither.error(fileRes.getError());
        }

        // Update and Save Entity
        doctor.setRegistrationCertificateUrl(fileRes.getValue());
        doctor = doctorRepo.saveAndFlush(doctor);

        // Prepare Response
        StaffDetails staffDetails = staffDetailHelper.buildStaffDetailsFromId(doctor.getStaffId());
        return ResEither.value(staffDetails);
    }

    //endregion

    //region Digital Signature (Doctor Only)

    @Transactional
    public StaffDetails updateDigitalSignature(CurrentStaff actor, Long staffId, MultipartFile file) {
        staffAccessService.ensureAuthorized(actor);
        Assert.notNull(staffId, "staffId must not be null");

        var resEither = doUpdateDigitalSignature(actor, staffId, file);

        return unwrapOrThrow(resEither, file,
                ms.get(MStaffMgmt.update_digital_signature_failed_title),
                ms.get(MStaffMgmt.remove_digital_signature_failed_title)
        );
    }

    private ResEither<HttpError, StaffDetails> doUpdateDigitalSignature(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Fetch Doctor
        ResEither<HttpError, DoctorEntity> fetchRes = fetchDoctor(actor, staffId);
        if (fetchRes.isError()) {
            return ResEither.error(fetchRes.getError());
        }
        DoctorEntity doctor = fetchRes.getValue();

        // Process File Upload/Deletion
        ResEither<HttpError, String> fileRes = processFileUpload(
                file,
                doctor.getDigitalSignatureUrl(),
                staffConfig.getDigitalSignatureMaxFileSize().toBytes(),
                staffConfig.getDigitalSignatureAllowedExtensions(),
                staffConfig.getDigitalSignatureStorageDir(),
                staffId
        );
        if (fileRes.isError()) {
            return ResEither.error(fileRes.getError());
        }

        // Update and Save Entity
        doctor.setDigitalSignatureUrl(fileRes.getValue());
        doctor = doctorRepo.saveAndFlush(doctor);

        // Prepare Response
        StaffDetails staffDetails = staffDetailHelper.buildStaffDetailsFromId(doctor.getStaffId());
        return ResEither.value(staffDetails);
    }

    //endregion

    //region Helper Methods

    // Handles the common logic for processing a ResEither
    private StaffDetails unwrapOrThrow(
            ResEither<HttpError, StaffDetails> resEither,
            MultipartFile file,
            String updateFailedTitle,
            String removeFailedTitle
    ) {
        if (resEither.isError()) {
            String title = (file == null) ? removeFailedTitle : updateFailedTitle;
            throw HttpException.fromError(title, resEither.getError());
        }
        return resEither.getValue();
    }

    // Handles the complete file processing logic
    private ResEither<HttpError, String> processFileUpload(
            MultipartFile file,
            String existingUrl,
            long maxFileSize,
            LinkedHashSet<String> allowedExtensions,
            String storageDir,
            Long staffId
    ) {
        try {
            if (file == null) {
                // Delete Logic
                if (existingUrl != null) {
                    boolean isDeleted = localFileStorageService.deleteFile(existingUrl);
                    if (!isDeleted) {
                        log.warn("Failed to delete existing file for staffId: {} at path: {}", staffId, existingUrl);
                    }
                }

                // Return null to indicate deletion
                return ResEither.value(null);
            } else {
                // Upload Logic
                // Validate File
                String validationError = validateFile(file, maxFileSize, allowedExtensions);
                if (validationError != null) {
                    return ResEither.error(HttpError.badRequest(validationError));
                }

                // Save new file
                SaveFileRes saveFileRes = localFileStorageService.saveFile(file, storageDir);

                // Delete old file
                if (existingUrl != null) {
                    boolean isDeleted = localFileStorageService.deleteFile(existingUrl);
                    if (!isDeleted) {
                        log.warn("Failed to remove old file after uploading new one for staffId: {} and path: {}", staffId, existingUrl);
                    }
                }

                // Return new URL
                return ResEither.value(saveFileRes.getRelativeURL());
            }
        } catch (IOException e) {
            log.error("Failed to save file for staffId: {}", staffId, e);
            HttpError ioError = HttpError.serverError(ms.get(MError.upload_file_file_save_failed));
            return ResEither.error(ioError);
        }
    }


    private ResEither<HttpError, StaffEntity> fetchStaff(CurrentStaff actor, Long staffId) {
        //TODO: Introduce Scope Checks
        StaffEntity staff = staffRepo.findById(staffId).orElse(null);
        if (staff == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.staff_not_found_details));
            return ResEither.error(error);
        }
        return ResEither.value(staff);
    }

    private ResEither<HttpError, DoctorEntity> fetchDoctor(CurrentStaff actor, Long staffId) {
        //TODO: Introduce Scope Checks
        DoctorEntity doctor = doctorRepo.findById(staffId).orElse(null);
        if (doctor == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.doctor_not_found_details));
            return ResEither.error(error);
        }
        return ResEither.value(doctor);
    }

    private String validateFile(MultipartFile file, long maxFileSize, LinkedHashSet<String> allowedExtensions) {
        // Validate File
        if (file == null || file.isEmpty()) {
            return ms.get(MError.upload_file_file_required);
        }

        // Validate Extension
        String fileExtension = StringUtils.trimToNull(FilenameUtils.getExtension(file.getOriginalFilename()));
        if (fileExtension == null || !allowedExtensions.contains(fileExtension.toLowerCase())) {
            String allowedExtStr = String.join(", ", allowedExtensions);
            return ms.get(MError.upload_file_file_extension_not_allowed, fileExtension, allowedExtStr);
        }

        // Validate Max File Size
        if (file.getSize() > maxFileSize) {
            String readableMaxSize = FileSizeUtils.bytesToHumanReadable(maxFileSize);
            String readableFileSize = FileSizeUtils.bytesToHumanReadable(file.getSize());
            return ms.get(MError.upload_file_file_size_exceeded, readableFileSize, readableMaxSize);
        }
        return null;
    }

    //endregion
}