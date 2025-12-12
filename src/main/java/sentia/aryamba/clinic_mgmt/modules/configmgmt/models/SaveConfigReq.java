package sentia.aryamba.clinic_mgmt.modules.configmgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigConst;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataType;

/**
 * Request model for saving a configuration item.
 * Facility ID is automatically derived from the current authenticated staff.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveConfigReq {
    
    /**
     * Config ID for updates. Null for new configs.
     */
    private Long configId;
    
    @NotBlank(message = "Config key is required")
    @Size(max = ConfigConst.CONFIG_KEY_MAX_LEN, message = "Config key must be at most " + ConfigConst.CONFIG_KEY_MAX_LEN + " characters long")
    private String configKey;
    
    private String configValue;
    
    private ConfigDataType dataType;
    
    private String configGroup;
}
