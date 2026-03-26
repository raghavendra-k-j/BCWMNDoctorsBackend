package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import java.io.File;
import java.time.Duration;
import java.util.LinkedHashSet;

@Component
@Getter
@RequiredArgsConstructor
public class PatientConfig {

    private final FileStorageConfig fileStorageConfig;

    //region Auth Config

    @Value("${auth.patient.logout-all-sessions-on-new-login:false}")
    private boolean logoutAllSessionsOnNewLogin;

    /**
     * TTL for patient sessions. Default is 24 hours (PT24H).
     */
    @Value("${auth.patient.session-ttl:PT24H}")
    private Duration sessionTtl;

    //endregion

    //region Media Config - Profile Picture
    @Value("${patient.profile-picture.max-file-size:2MB}")
    private DataSize profilePictureMaxFileSize;

    @Value("#{'${patient.profile-picture.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private LinkedHashSet<String> profilePictureAllowedExtensions;

    @Value("${patient.profile-picture.storage-dir:}")
    private String profilePictureStorageDir;

    @PostConstruct
    public void init() {
        profilePictureStorageDir = StringUtils.trimToNull(profilePictureStorageDir);
        if (profilePictureStorageDir == null) {
            profilePictureStorageDir = fileStorageConfig.getDataDirPath() + File.separator + "patient-profile-pictures";
        }
    }
}
