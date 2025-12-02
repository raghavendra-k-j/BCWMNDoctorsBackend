package sentia.aryamba.clinic_mgmt.modules.appconfig;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
@Component
@ConfigurationProperties(prefix = "app.config")
@Data
public class ConfigStorageProperties {

    private String filepath;
    private String filename;

    public String getFullPath() {
        return filepath + "/" + filename;
    }
}
