package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import java.io.File;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashSet;

@Component
@Getter
@RequiredArgsConstructor
public class StaffConfig {

    private final FileStorageConfig fileStorageConfig;

    //region Auth Config

    @Value("${staff.auth.logout-all-sessions-on-new-login:true}")
    private boolean logoutAllSessionsOnNewLogin;

    @Value("${staff.auth.auth-header-prefix:Bearer }")
    private String authHeaderPrefix;

    @Value("${staff.auth.session-ttl:PT12H}")
    private Duration sessionTtl;

    //endregion

    //region Media Config - Profile Picture
    @Value("${staff.profile-picture.max-file-size:2MB}")
    private DataSize profilePictureMaxFileSize;

    @Value("#{'${staff.profile-picture.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private LinkedHashSet<String> profilePictureAllowedExtensions;

    @Value("${staff.profile-picture.storage-dir:}")
    private String profilePictureStorageDir;
    //endregion

    //region Media Config - Registration Certificate
    @Value("${staff.registration-certificate.max-file-size:5MB}")
    private DataSize registrationCertificateMaxFileSize;

    @Value("#{'${staff.registration-certificate.allowed-extensions:jpg,jpeg,png,pdf}'.split(',')}")
    private LinkedHashSet<String> registrationCertificateAllowedExtensions;

    @Value("${staff.registration-certificate.storage-dir:}")
    private String registrationCertificateStorageDir;
    //endregion

    //region Media Config - Digital Signature
    @Value("${staff.digital-signature.max-file-size:1MB}")
    private DataSize digitalSignatureMaxFileSize;

    @Value("#{'${staff.digital-signature.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private LinkedHashSet<String> digitalSignatureAllowedExtensions;

    @Value("${staff.digital-signature.storage-dir:}")
    private String digitalSignatureStorageDir;
    //endregion


    //region Fee Config
    @Value("${staff.fee.min-amount:1}")
    private BigDecimal minFeeAmount;

    @Value("${staff.fee.max-amount:10000}")
    private BigDecimal maxFeeAmount;
    //endregion


    @PostConstruct
    public void init() {
        // Build full storage paths using FileStorageConfig
        profilePictureStorageDir = StringUtils.trimToNull(profilePictureStorageDir);
        if (profilePictureStorageDir == null) {
            profilePictureStorageDir = fileStorageConfig.getDataDirPath() + File.separator + "staff-profile-pictures";
        }

        registrationCertificateStorageDir = StringUtils.trimToNull(registrationCertificateStorageDir);
        if (registrationCertificateStorageDir == null) {
            registrationCertificateStorageDir = fileStorageConfig.getDataDirPath() + File.separator + "staff-reg-certificates";
        }

        digitalSignatureStorageDir = StringUtils.trimToNull(digitalSignatureStorageDir);
        if (digitalSignatureStorageDir == null) {
            digitalSignatureStorageDir = fileStorageConfig.getDataDirPath() + File.separator + "staff-digital-signatures";
        }
    }
}