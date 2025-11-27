package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public class PermissionConst {

    private PermissionConst() {
    }

    public static final String TBL_PERMISSION = "permission";

    // Column Names
    public static final String COL_PERMISSION_ID = "permission_id";
    public static final String COL_NAME = "perm_name";
    public static final String COL_DESCRIPTION = "perm_description";
    public static final String COL_DISPLAY_ORDER = "perm_display_order";
    public static final String COL_PERMISSION_GROUP_ID = "perm_group_id";
    public static final String COL_IMPLICIT_IDS = "perm_implicit_ids";

    // Length Constants
    public static final int ID_MAX_LEN = 100;
    public static final int NAME_MAX_LEN = 150;
    public static final int DESCRIPTION_MAX_LEN = 255;
}