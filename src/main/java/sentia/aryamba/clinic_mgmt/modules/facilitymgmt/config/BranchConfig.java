package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;
import sentia.aryamba.clinic_mgmt.config.FileStorageConfig;

import java.io.File;
import java.util.LinkedHashSet;

/**
 * Code Review: COMPLETED
 */
@Component
@Getter
@RequiredArgsConstructor
public class BranchConfig {

    private final FileStorageConfig fileStorageConfig;

    @Value("${facility.branch.logo.max-file-size:2MB}")
    private DataSize logoMaxFileSize;

    @Value("#{'${facility.branch.logo.allowed-extensions:jpg,jpeg,png}'.split(',')}")
    private LinkedHashSet<String> logoAllowedExtensions;

    @Value("${facility.branch.logo.storage-dir:}")
    private String logoStorageDir;

    @Value("${facility.branch.logo.aspect-ratio:2.8:1}")
    private String logoAspectRatio;

    @PostConstruct
    public void init() {
        logoStorageDir = StringUtils.trimToNull(logoStorageDir);
        if (logoStorageDir == null) {
            logoStorageDir = fileStorageConfig.getDataDirPath() + File.separator + "branch-logos";
        }
    }
}
