package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
import sentia.aryamba.clinic_mgmt.core.utils.FileSizeUtils;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupStepNotMatchException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.DoctorProfileSetupException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.MultipartFileValidationException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.DoctorProfileSetupData;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.DoctorProfileSetupRequest;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.filestorage.LocalFileStorageService;
import sentia.aryamba.clinic_mgmt.modules.filestorage.SaveFileRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * Service for handling doctor profile setup during account setup flow.
 * Validates and uploads registration certificate and digital signature.
 * Stores doctor profile data temporarily as JSON until account setup is fully completed.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class DoctorProfileSetupService {

    private final AccountSetupRepo accountSetupRepo;
    private final AccountSetupStateService accountSetupStateService;
    private final LocalFileStorageService localFileStorageService;
    private final StaffConfig staffConfig;
    private final AccountSetupCompletionHelper accountSetupCompletionHelper;
    private final ObjectMapper objectMapper;

    /**
     * Completes doctor profile setup.
     * Validates and uploads registration certificate and digital signature (both mandatory).
     * Stores doctor profile data temporarily in AccountSetupEntity as JSON.
     * Triggers automatic account setup completion after successful setup.
     *
     * @param accountSetupId The account setup ID
     * @param request        Doctor profile data with files
     * @return Updated account setup state (should be COMPLETED)
     * @throws DoctorProfileSetupException       if validation fails
     * @throws AccountSetupStepNotMatchException if not on DOCTOR_PROFILE_SETUP step
     */
    @Transactional
    public AccountSetupState setupDoctorProfile(
            @NotBlank String accountSetupId,
            @NotNull @Valid DoctorProfileSetupRequest request
    ) {
        // Validate account setup entity
        AccountSetupEntity entity = accountSetupStateService.requireActiveAccountSetupEntity(accountSetupId);

        // Get current state and verify step is {@link AccountSetupStep#DOCTOR_PROFILE_SETUP}
        AccountSetupState currentState = accountSetupStateService.getCurrentState(accountSetupId);
        if (!AccountSetupStep.DOCTOR_PROFILE_SETUP.equals(currentState.getCurrentStep())) {
            throw new AccountSetupStepNotMatchException(
                    currentState.getCurrentStep(),
                    AccountSetupStep.DOCTOR_PROFILE_SETUP
            );
        }

        // Verify this is a doctor account
        if (!UserType.STAFF.equals(entity.getUserType())) {
            throw new DoctorProfileSetupException("Doctor profile setup is only for staff accounts");
        }

        // Upload and validate registration certificate
        String certificateUrl = uploadAndValidateRegistrationCertificate(request.getRegistrationCertificate());

        // Upload and validate digital signature
        String signatureUrl = uploadAndValidateDigitalSignature(request.getDigitalSignature());

        // Build doctor profile DTO and convert to Map for JSON storage
        DoctorProfileSetupData profileData = DoctorProfileSetupData.builder()
                .qualification(request.getQualification())
                .speciality(request.getSpeciality())
                .registrationNo(request.getRegistrationNo())
                .careerStartDate(request.getCareerStartDate())
                .registrationCertificateUrl(certificateUrl)
                .digitalSignatureUrl(signatureUrl)
                .build();

        // Convert DTO to Map using ObjectMapper
        @SuppressWarnings("unchecked")
        Map<String, Object> profileMap = objectMapper.convertValue(profileData, Map.class);
        entity.setTempDoctorProfileData(profileMap);

        // Mark doctor profile setup as completed
        entity.setDoctorProfileSetupCompletedAt(LocalDateTime.now());
        accountSetupRepo.save(entity);

        log.debug("Doctor profile setup completed for accountSetupId: {}", accountSetupId);

        // Get final state BEFORE completing account setup (entity becomes inactive after completion)
        AccountSetupState finalState = accountSetupStateService.getCurrentState(accountSetupId);

        // Trigger automatic account setup completion
        accountSetupCompletionHelper.completeAccountSetup(accountSetupId);

        log.debug("Account setup auto-completed for doctor, accountSetupId: {}", accountSetupId);

        // Return final state (COMPLETED)
        return finalState;
    }

    /**
     * Uploads and validates the registration certificate file.
     */
    private String uploadAndValidateRegistrationCertificate(MultipartFile file) {
        validateMultipartFile(
                file,
                staffConfig.getRegistrationCertificateMaxFileSize().toBytes(),
                staffConfig.getRegistrationCertificateAllowedExtensions()
        );

        try {
            SaveFileRes result = localFileStorageService.saveFile(
                    file,
                    staffConfig.getRegistrationCertificateStorageDir()
            );
            log.debug("Registration certificate uploaded successfully: {}", result.getRelativeURL());
            return result.getRelativeURL();
        } catch (IOException e) {
            throw new DoctorProfileSetupException("Failed to save registration certificate: " + e.getMessage());
        }
    }

    /**
     * Uploads and validates the digital signature file.
     */
    private String uploadAndValidateDigitalSignature(MultipartFile file) {
        validateMultipartFile(
                file,
                staffConfig.getDigitalSignatureMaxFileSize().toBytes(),
                staffConfig.getDigitalSignatureAllowedExtensions()
        );

        try {
            SaveFileRes result = localFileStorageService.saveFile(
                    file,
                    staffConfig.getDigitalSignatureStorageDir()
            );
            log.debug("Digital signature uploaded successfully: {}", result.getRelativeURL());
            return result.getRelativeURL();
        } catch (IOException e) {
            throw new DoctorProfileSetupException("Failed to save digital signature: " + e.getMessage());
        }
    }

    /**
     * Validates a multipart file for size and extension.
     */
    private void validateMultipartFile(
            MultipartFile file,
            long maxFileSizeBytes,
            LinkedHashSet<String> allowedExtensions
    ) {
        if (file == null || file.isEmpty()) {
            throw new MultipartFileValidationException("File is required");
        }

        // Check file size
        if (file.getSize() > maxFileSizeBytes) {
            String readableMaxSize = FileSizeUtils.bytesToHumanReadable(maxFileSizeBytes);
            String readableFileSize = FileSizeUtils.bytesToHumanReadable(file.getSize());
            String formattedError = String.format("File size %s exceeds maximum allowed size of %s", readableFileSize, readableMaxSize);
            throw new MultipartFileValidationException(
                    formattedError,
                    maxFileSizeBytes,
                    file.getSize(),
                    null,
                    null
            );
        }

        // Check file extension
        String extension = StringUtils.trimToNull(FilenameUtils.getExtension(file.getOriginalFilename()));
        if (extension == null || !allowedExtensions.contains(extension.toLowerCase())) {
            String formattedAllowedExtensions = String.join(", ", allowedExtensions);
            String formattedError = String.format("Invalid file type: %s. Allowed types: %s", extension, formattedAllowedExtensions);
            throw new MultipartFileValidationException(
                    formattedError,
                    null,
                    null,
                    allowedExtensions,
                    extension
            );
        }
    }
}