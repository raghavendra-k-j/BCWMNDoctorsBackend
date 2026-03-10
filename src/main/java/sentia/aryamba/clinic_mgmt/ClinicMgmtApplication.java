package sentia.aryamba.clinic_mgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import sentia.aryamba.clinic_mgmt.config.StorageProperties;
import sentia.aryamba.clinic_mgmt.modules.notification.templateengine.EmailTemplateProperties;

import java.util.HashMap;
import java.util.Map;

@EnableTransactionManagement
@SpringBootApplication
@EnableConfigurationProperties({StorageProperties.class, EmailTemplateProperties.class})
@EnableScheduling
public class ClinicMgmtApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ClinicMgmtApplication.class);
        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.config.location", "file:properties/");
        app.setDefaultProperties(properties);
        app.run(args);
    }

}