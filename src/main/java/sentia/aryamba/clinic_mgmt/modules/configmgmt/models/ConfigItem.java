package sentia.aryamba.clinic_mgmt.modules.configmgmt.models;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigItem {
    private Long configId;
    private Long facilityId;
    private String configKey;
    private String configValue;
    private ConfigDataType dataType;
    private String configGroup;
    private LocalDateTime updatedAt;
}
