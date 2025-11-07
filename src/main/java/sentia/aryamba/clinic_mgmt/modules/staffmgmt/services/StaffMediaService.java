package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.FileNameGenUtil;
import sentia.aryamba.clinic_mgmt.core.utils.FilePathUtils;
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffMediaService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final StaffConfig staffConfig;
    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;

    //region Public API

    @Transactional
    public StaffDetails updateProfilePicture(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Verify access
        staffAccessService.ensureAuthorized(actor);

        // Validate file
        validateFile(file, "Profile picture");
        validateFileSize(file, staffConfig.getProfilePictureMaxFileSize().toBytes(), "Profile picture");
        validateFileExtension(file, staffConfig.getProfilePictureAllowedExtensions(), "Profile picture");

        // Fetch staff entity
        StaffEntity staff = fetchStaff(actor, staffId);

        // Delete old profile picture if exists
        if (staff.getProfilePictureUrl() != null) {
            deleteFileIfExists(staff.getProfilePictureUrl());
        }

        // Upload new file
        String fileUrl = uploadFile(
                file,
                staffConfig.getProfilePictureStoragePath(),
                "staff_" + staffId + "_profile"
        );

        // Update staff entity
        staff.setProfilePictureUrl(fileUrl);
        staff.setActor(actor.getId(), actor.getUsername());
        staffRepo.save(staff);

        // Return updated details
        return staffDetailHelper.buildStaffDetailsFromId(staffId);
    }

    @Transactional
    public StaffDetails updateRegistrationCertificate(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Verify access
        staffAccessService.ensureAuthorized(actor);

        // Validate file
        validateFile(file, "Registration certificate");
        validateFileSize(file, staffConfig.getRegistrationCertificateMaxFileSize().toBytes(), "Registration certificate");
        validateFileExtension(file, staffConfig.getRegistrationCertificateAllowedExtensions(), "Registration certificate");

        // Fetch staff and doctor entities
        StaffEntity staff = fetchStaff(actor, staffId);
        DoctorEntity doctor = fetchDoctor(staffId);

        // Delete old certificate if exists
        if (doctor.getRegistrationCertificateUrl() != null) {
            deleteFileIfExists(doctor.getRegistrationCertificateUrl());
        }

        // Upload new file
        String fileUrl = uploadFile(
                file,
                staffConfig.getRegistrationCertificateStoragePath(),
                "staff_" + staffId + "_cert"
        );

        // Update doctor entity
        doctor.setRegistrationCertificateUrl(fileUrl);
        doctor.setActor(actor.getId(), actor.getUsername());
        doctorRepo.save(doctor);

        // Return updated details
        return staffDetailHelper.buildStaffDetailsFromId(staffId);
    }

    @Transactional
    public StaffDetails updateDigitalSignature(CurrentStaff actor, Long staffId, MultipartFile file) {
        // Verify access
        staffAccessService.ensureAuthorized(actor);

        // Validate file
        validateFile(file, "Digital signature");
        validateFileSize(file, staffConfig.getDigitalSignatureMaxFileSize().toBytes(), "Digital signature");
        validateFileExtension(file, staffConfig.getDigitalSignatureAllowedExtensions(), "Digital signature");

        // Fetch staff and doctor entities
        StaffEntity staff = fetchStaff(actor, staffId);
        DoctorEntity doctor = fetchDoctor(staffId);

        // Delete old signature if exists
        if (doctor.getDigitalSignatureUrl() != null) {
            deleteFileIfExists(doctor.getDigitalSignatureUrl());
        }

        // Upload new file
        String fileUrl = uploadFile(
                file,
                staffConfig.getDigitalSignatureStoragePath(),
                "staff_" + staffId + "_signature"
        );

        // Update doctor entity
        doctor.setDigitalSignatureUrl(fileUrl);
        doctor.setActor(actor.getId(), actor.getUsername());
        doctorRepo.save(doctor);

        // Return updated details
        return staffDetailHelper.buildStaffDetailsFromId(staffId);
    }

    //endregion

    //region Entity Fetching

    private StaffEntity fetchStaff(CurrentStaff actor, Long staffId) {
        // Fetch staff from database
        StaffEntity staff = staffRepo.findByFacilityIdAndBranchIdAndId(
                actor.getFacilityId(),
                actor.getBranchId(),
                staffId
        ).orElse(null);

        if (staff == null) {
            throw HttpException.notFound("Staff member not found. Please check the staff ID and try again.");
        }

        return staff;
    }

    private DoctorEntity fetchDoctor(Long staffId) {
        // Fetch doctor record from database
        DoctorEntity doctor = doctorRepo.findById(staffId).orElse(null);

        if (doctor == null) {
            throw HttpException.badRequest("This staff member is not a doctor. Registration certificates and digital signatures can only be uploaded for doctors.");
        }

        return doctor;
    }

    //endregion

    //region File Validation

    private void validateFile(MultipartFile file, String fileType) {
        // Check if file is provided
        if (file == null || file.isEmpty()) {
            throw HttpException.badRequest(fileType + " is required. Please select a file to upload.");
        }

        // Check if file has a name
        if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
            throw HttpException.badRequest("Invalid file. The uploaded file must have a valid name.");
        }
    }

    private void validateFileSize(MultipartFile file, long maxSizeBytes, String fileType) {
        // Check if file size exceeds limit
        if (file.getSize() > maxSizeBytes) {
            String maxSizeReadable = FileSizeUtils.bytesToHumanReadable(maxSizeBytes);
            String actualSizeReadable = FileSizeUtils.bytesToHumanReadable(file.getSize());
            throw HttpException.badRequest(
                    fileType + " is too large. Maximum allowed size is " + maxSizeReadable +
                            ", but the uploaded file is " + actualSizeReadable + ". Please choose a smaller file."
            );
        }
    }

    private void validateFileExtension(MultipartFile file, List<String> allowedExtensions, String fileType) {
        // Get file extension
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());

        if (extension == null || extension.trim().isEmpty()) {
            throw HttpException.badRequest(
                    "Invalid file type. The uploaded file must have a valid extension."
            );
        }

        // Check if extension is allowed
        boolean isAllowed = allowedExtensions.stream()
                .anyMatch(ext -> ext.equalsIgnoreCase(extension));

        if (!isAllowed) {
            String allowedExtsString = String.join(", ", allowedExtensions);
            throw HttpException.badRequest(
                    fileType + " has an unsupported file type. Allowed formats are: " +
                            allowedExtsString + ". Please upload a file in one of these formats."
            );
        }
    }

    //endregion

    //region File Operations

    private String uploadFile(MultipartFile file, String storagePath, String fileNamePrefix) {
        try {
            // Create storage directory if not exists
            FilePathUtils.createDirIfNotExists(storagePath);

            // Generate unique file name
            String originalFilename = file.getOriginalFilename();
            String extension = FilenameUtils.getExtension(originalFilename);
            String sanitizedBaseName = FilePathUtils.sanitizeFileName4URL(
                    FilenameUtils.getBaseName(originalFilename),
                    null,
                    "file",
                    fileNamePrefix + "_",
                    null
            );
            String uniqueFileName = FileNameGenUtil.genTimeBasedFileName(sanitizedBaseName + "." + extension);

            // Build full file path
            String filePath = storagePath + File.separator + uniqueFileName;

            // Save file to disk
            Path targetPath = Paths.get(filePath);
            Files.write(targetPath, file.getBytes());

            // Return relative URL path
            return FilePathUtils.relativePathToRelativeUrl(filePath);

        } catch (IOException e) {
            throw HttpException.serverError(
                    "Failed to upload file. An error occurred while saving the file to the server. Please try again."
            );
        }
    }

    private void deleteFileIfExists(String fileUrl) {
        // Convert URL to file path
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return;
        }

        try {
            String filePath = FilePathUtils.convert2OSRelativePath(fileUrl);
            Path path = Paths.get(filePath);

            // Delete file if exists
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            // Log error but don't throw exception (old file deletion is not critical)
            // In production, use proper logging framework
            System.err.println("Failed to delete old file: " + fileUrl + " - " + e.getMessage());
        }
    }

    //endregion
}
