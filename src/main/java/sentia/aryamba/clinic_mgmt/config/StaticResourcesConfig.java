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

    @Value("${file-storage.sms-templates-dir-name:sms-templates}")
    private String smsTemplatesDirName;

    @Value("${file-storage.whatsapp-templates-dir-name:whatsapp-templates}")
    private String whatsappTemplatesDirName;

    private String emailTemplatesDirPath;
    private String smsTemplatesDirPath;
    private String whatsappTemplatesDirPath;

    @PostConstruct
    public void init() {
        String staticPath = fileStorageConfig.getStaticDirPath();
        emailTemplatesDirPath = staticPath + File.separator + emailTemplatesDirName;
        smsTemplatesDirPath = staticPath + File.separator + smsTemplatesDirName;
        whatsappTemplatesDirPath = staticPath + File.separator + whatsappTemplatesDirName;
    }

    public String getEmailTemplatePath(String fileName) {
        return emailTemplatesDirPath + File.separator + fileName;
    }

    public String getSmsTemplatePath(String fileName) {
        return smsTemplatesDirPath + File.separator + fileName;
    }

    public String getWhatsappTemplatePath(String fileName) {
        return whatsappTemplatesDirPath + File.separator + fileName;
    }
}

