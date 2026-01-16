package sentia.aryamba.clinic_mgmt.modules.audit;

public class AuditConst {

    public static final String TBL_AUDIT = "audit_log";

    // Column Names
    public static final String COL_ID = "audit_log__id";
    public static final String COL_ACTION = "audt_action";
    public static final String COL_USER_TYPE = "audt_user_type";
    public static final String COL_USER_NAME = "audt_user_name";
    public static final String COL_TBL_NAME = "audt_tbl_name";
    public static final String COL_COLUMN_NAME = "audt_column_name";
    public static final String COL_RECORD_ID = "audt_record_id";
    public static final String COL_OLD_VALUE = "audt_old_value";
    public static final String COL_NEW_VALUE = "audt_new_value";

    // Length Constraints
    public static final int ACTION_MAX_LEN = 50;
    public static final int AUDIT_USERNAME_MAX_LEN = 120;
    public static final int TBL_NAME_MAX_LEN = 50;
    public static final int COLUMN_NAME_MAX_LEN = 50;
    public static final int RECORD_ID_MAX_LEN = 50;
}