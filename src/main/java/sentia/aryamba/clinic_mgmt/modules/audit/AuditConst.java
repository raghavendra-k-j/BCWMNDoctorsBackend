package sentia.aryamba.clinic_mgmt.modules.audit;

public class AuditConst {

    public static final String TBL_AUDIT = "audit_log";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_ACTION = "action";
    public static final String COL_USER_NAME = "user_name";
    public static final String COL_TBL_NAME = "table_name";
    public static final String COL_COLUMN_NAME = "column_name";
    public static final String COL_RECORD_ID = "record_id";
    public static final String COL_OLD_VALUE = "old_value";
    public static final String COL_NEW_VALUE = "new_value";

    // Length Constraints
    public static final int ACTION_MAX_LEN = 50;
    public static final int AUDIT_USERNAME_MAX_LEN = 120;
    public static final int TBL_NAME_MAX_LEN = 50;
    public static final int COLUMN_NAME_MAX_LEN = 50;
    public static final int RECORD_ID_MAX_LEN = 50;
}