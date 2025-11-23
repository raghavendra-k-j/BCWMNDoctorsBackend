package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
@RequiredArgsConstructor
public class AppConfig {

    //TODO: Move this to database for better security
    @Value("${app.super-admin.password:Test@123}")
    private String superAdminPassword;

    @PostConstruct
    private void validate() {
        if (StringUtils.isBlank(superAdminPassword)) {
            throw new IllegalStateException("Super Admin password must not be blank");
        }
    }


}