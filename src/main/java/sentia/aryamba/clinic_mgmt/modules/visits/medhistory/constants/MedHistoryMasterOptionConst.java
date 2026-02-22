package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants;

/**
 * Code Review: COMPLETED
 */
public class MedHistoryMasterOptionConst {

    // Table Name
    public static final String TBL_MED_HISTORY_MASTER_OPTION = "med_history_master_option";

    // Primary Key
    public static final String COL_MED_HISTORY_MASTER_OPTION_ID = "med_history_master_option_id";

    // Foreign Key
    public static final String COL_MED_HISTORY_MASTER_ID = "med_history_master_id";

    // Business Columns
    public static final String COL_MHMO_NAME = "mhmo_name";
    public static final String COL_MHMO_DISPLAY_ORDER = "mhmo_display_order";

    // Length Constants
    public static final int NAME_MAX_LEN = 255;
}
