package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants;

public final class BranchConst {

    private BranchConst() {}

    public static final String TBL_BRANCH = "facility_branch";

    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_BRANCH_CODE = "fbrn_branch_code";//TODO
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_NAME = "fbrn_name";
    public static final String COL_TYPE = "fbrn_type";
    public static final String COL_LOGO_URL = "fbrn_logo";
    public static final String COL_ADDRESS_LINE1 = "fbrn_address_line1";
    public static final String COL_ADDRESS_LANDMARK = "fbrn_address_landmark";
    public static final String COL_CITY = "fbrn_city";
    public static final String COL_STATE = "fbrn_state";
    public static final String COL_PINCODE = "fbrn_pincode";
    public static final String COL_COUNTRY = "fbrn_country";
    public static final String COL_PHONE = "fbrn_contact_number";
    public static final String COL_WEBSITE = "fbrn_website";
    public static final String COL_EMAIL = "fbrn_email";

    public static final int NAME_MAX_LEN = 100;
    public static final int TYPE_MAX_LEN = 50;
    public static final int BRANCH_CODE_MAX_LEN = 32;
}
