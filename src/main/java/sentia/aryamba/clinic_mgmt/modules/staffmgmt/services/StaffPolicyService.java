package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.modules.commons.models.CommonFormPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.FileUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ImageUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertPolicy;

/**
 * Service that provides staff-related upsert policy configuration.
 */
@Service
@RequiredArgsConstructor
public class StaffPolicyService {

    private final StaffConfig staffConfig;

    public StaffUpsertPolicy getStaffUpsertPolicy() {
        StaffUpsertPolicy upsertPolicy = new StaffUpsertPolicy();
        upsertPolicy.setProfileUploadPolicy(getProfileUploadPolicy());
        upsertPolicy.setSignUploadPolicy(getSignUploadPolicy());
        upsertPolicy.setCertUploadPolicy(getCertUploadPolicy());
        upsertPolicy.setCommonFormPolicy(new CommonFormPolicy());
        return upsertPolicy;
    }

    private ImageUploadPolicy getProfileUploadPolicy() {
        return ImageUploadPolicy.builder()
                .maxFileSize(staffConfig.getProfilePictureMaxFileSize().toBytes())
                .supportedExtensions(staffConfig.getProfilePictureAllowedExtensions())
                .build();
    }

    private FileUploadPolicy getSignUploadPolicy() {
        return FileUploadPolicy.builder()
                .maxFileSize(staffConfig.getDigitalSignatureMaxFileSize().toBytes())
                .supportedExtensions(staffConfig.getDigitalSignatureAllowedExtensions())
                .build();
    }

    private FileUploadPolicy getCertUploadPolicy() {
        return FileUploadPolicy.builder()
                .maxFileSize(staffConfig.getRegistrationCertificateMaxFileSize().toBytes())
                .supportedExtensions(staffConfig.getRegistrationCertificateAllowedExtensions())
                .build();
    }
}