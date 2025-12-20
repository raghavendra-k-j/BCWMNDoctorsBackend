package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Getter
@Configuration
@RequiredArgsConstructor
public class StaticResourcesConfig {

    private final FileStorageConfig fileStorageConfig;

    @Value("${file-storage.email-templates-dir-name:email-templates}")
    private String emailTemplatesDirName;

    private String emailTemplatesDirPath;

    @PostConstruct
    public void init() {
        emailTemplatesDirPath = fileStorageConfig.getStaticDirPath() + File.separator + emailTemplatesDirName;
    }

    /**
     * Get the absolute path for an email template file.
     * @param fileName The name of the template file (e.g., "staff-created.html")
     * @return The absolute path to the file.
     */
    public String getEmailTemplatePath(String fileName) {
        return emailTemplatesDirPath + File.separator + fileName;
    }
}
