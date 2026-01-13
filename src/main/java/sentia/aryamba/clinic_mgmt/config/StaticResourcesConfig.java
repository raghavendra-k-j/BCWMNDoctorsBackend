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

    @Value("${file-storage.messaging-templates-dir-name:messaging-templates}")
    private String messagingTemplatesDirName;

    @Value("${file-storage.webpages-dir-name:webpages}")
    private String webpagesDirName;

    private String messagingTemplatesDirPath;
    private String webpagesDirPath;

    @PostConstruct
    public void init() {
        String staticPath = fileStorageConfig.getStaticDirPath();
        messagingTemplatesDirPath = staticPath + File.separator + messagingTemplatesDirName;
        webpagesDirPath = staticPath + File.separator + webpagesDirName;
    }

    public String getMessagingTemplatesBasePath() {
        return messagingTemplatesDirPath;
    }

    public String getWebpagesBasePath() {
        return webpagesDirPath;
    }
}
