package sentia.aryamba.clinic_mgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.HashMap;
import java.util.Map;

@EnableTransactionManagement
@SpringBootApplication
public class ClinicMgmtApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ClinicMgmtApplication.class);
        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.config.location", "file:properties/");
        app.setDefaultProperties(properties);
        app.run(args);
    }

}
