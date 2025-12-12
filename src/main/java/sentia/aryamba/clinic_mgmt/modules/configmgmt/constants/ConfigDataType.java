package sentia.aryamba.clinic_mgmt.modules.configmgmt.constants;

/**
 * Enum representing the data type of a configuration value.
 * Used to determine how to parse the JSON-stored config value.
 */
public enum ConfigDataType {
    
    /**
     * Simple string value, stored as {"value": "..."}
     */
    STRING,
    
    /**
     * Numeric value (Integer/Long), stored as {"value": 123}
     */
    NUMBER,
    
    /**
     * Boolean value, stored as {"value": true}
     */
    BOOLEAN,
    
    /**
     * Complex JSON object, stored as-is
     */
    JSON,
    
    /**
     * JSON array, stored as-is
     */
    LIST
}
