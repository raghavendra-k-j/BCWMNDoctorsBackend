package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public class PermissionConst {

    private PermissionConst() {
    }

    public static final String TBL_PERMISSION = "permission";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DISPLAY_ORDER = "display_order";
    public static final String COL_GROUP_ID = "group_id";
    public static final String COL_IMPLICIT_IDS = "implicit_ids";

    // Length Constants
    public static final int ID_MAX_LEN = 100;
    public static final int NAME_MAX_LEN = 150;
    public static final int DESCRIPTION_MAX_LEN = 500;
    public static final int GROUP_ID_MAX_LEN = 100;
}