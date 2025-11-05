package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import java.io.File;
import java.time.Duration;
import java.util.List;

@Component
@Getter
public class StaffConfig {

    private final FileStorageConfig fileStorageConfig;

    public StaffConfig(FileStorageConfig fileStorageConfig) {
        this.fileStorageConfig = fileStorageConfig;
    }

    //region Auth Config

    @Value("${staff.auth.logout-all-sessions-on-new-login:true}")
    private boolean logoutAllSessionsOnNewLogin;

    @Value("${staff.auth.auth-header-prefix:Bearer }")
    private String authHeaderPrefix;

    @Value("${staff.auth.session-ttl:PT12H}")
    private Duration sessionTtl;

    //endregion

    //region Media Config - Profile Picture

    @Value("${staff.media.profile-picture.max-file-size:2MB}")
    private DataSize profilePictureMaxFileSize;

    @Value("#{'${staff.media.profile-picture.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private List<String> profilePictureAllowedExtensions;

    @Value("${staff.media.profile-picture.storage-dir:staff/profile-pictures}")
    private String profilePictureStorageDir;

    private String profilePictureStoragePath;

    //endregion

    //region Media Config - Registration Certificate

    @Value("${staff.media.registration-certificate.max-file-size:5MB}")
    private DataSize registrationCertificateMaxFileSize;

    @Value("#{'${staff.media.registration-certificate.allowed-extensions:jpg,jpeg,png,pdf}'.split(',')}")
    private List<String> registrationCertificateAllowedExtensions;

    @Value("${staff.media.registration-certificate.storage-dir:staff/registration-certificates}")
    private String registrationCertificateStorageDir;

    private String registrationCertificateStoragePath;

    //endregion

    //region Media Config - Digital Signature

    @Value("${staff.media.digital-signature.max-file-size:2MB}")
    private DataSize digitalSignatureMaxFileSize;

    @Value("#{'${staff.media.digital-signature.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private List<String> digitalSignatureAllowedExtensions;

    @Value("${staff.media.digital-signature.storage-dir:staff/digital-signatures}")
    private String digitalSignatureStorageDir;

    private String digitalSignatureStoragePath;

    //endregion

    @PostConstruct
    public void init() {
        // Build full storage paths using FileStorageConfig
        profilePictureStoragePath = fileStorageConfig.getDataDirPath() + File.separator + profilePictureStorageDir;
        registrationCertificateStoragePath = fileStorageConfig.getDataDirPath() + File.separator + registrationCertificateStorageDir;
        digitalSignatureStoragePath = fileStorageConfig.getDataDirPath() + File.separator + digitalSignatureStorageDir;
    }
}