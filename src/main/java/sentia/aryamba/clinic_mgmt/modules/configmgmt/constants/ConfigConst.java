package sentia.aryamba.clinic_mgmt.modules.configmgmt.constants;

/**
 * Database constants for the configuration management module.
 */
public class ConfigConst {
    
    // Table name
    public static final String TBL_CONFIG = "config";
    
    // Column names
    public static final String COL_CONFIG_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_CONFIG_KEY = "config_key";
    public static final String COL_CONFIG_VALUE = "config_value";
    public static final String COL_DATA_TYPE = "data_type";
    public static final String COL_CONFIG_GROUP = "config_group";
    public static final String COL_UPDATED_AT = "updated_at";
    
    // Constraints
    public static final int CONFIG_KEY_MAX_LEN = 60;
    
    // JSON value key for simple types
    public static final String JSON_VALUE_KEY = "value";
}
