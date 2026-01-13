package sentia.aryamba.clinic_mgmt.modules.configmgmt.exceptions;

import lombok.Getter;

@Getter
public class ConfigurationException extends RuntimeException {

    private final String configKey;
    private final Long facilityId;

    public ConfigurationException(String configKey, Long facilityId, String message) {
        super(message);
        this.configKey = configKey;
        this.facilityId = facilityId;
    }

    public static ConfigurationException missing(String configKey, Long facilityId) {
        String msg = String.format("Missing configuration: '%s' for facility ID: %d.", configKey, facilityId);
        return new ConfigurationException(configKey, facilityId, msg);
    }

    public static ConfigurationException invalid(String configKey, Long facilityId, String reason) {
        String msg = String.format("Invalid configuration: '%s' for facility ID: %d. Reason: %s", configKey, facilityId, reason);
        return new ConfigurationException(configKey, facilityId, msg);
    }
}
