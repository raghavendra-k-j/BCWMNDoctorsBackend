package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants;

/**
 * Code Review: COMPLETED
 */
public class MedHistoryMasterConst {

    // Table Name
    public static final String TBL_MED_HISTORY_MASTER = "med_history_master";

    // Primary Key
    public static final String COL_MED_HISTORY_MASTER_ID = "med_history_master_id";

    // Facility
    public static final String COL_FACILITY_ID = "facility_id";

    // Business Columns
    public static final String COL_CATEGORY = "mdhm_category";
    public static final String COL_NAME = "mdhm_name";
    public static final String COL_INPUT_TYPE = "mdhm_input_type";
    public static final String COL_DISPLAY_DEFAULT = "mdhm_display_default";
    public static final String COL_DISPLAY_ORDER = "mdhm_display_order";
    public static final String COL_NO_OPTION_LABEL    = "mdhm_no_option_label";
    public static final String COL_NO_OPTION_POSITION = "mdhm_no_option_position";

    // Length Constants
    public static final int NAME_MAX_LEN = 255;
    public static final int NO_OPTION_LABEL_MAX_LEN   = 100;
}