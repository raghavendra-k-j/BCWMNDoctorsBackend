package sentia.aryamba.clinic_mgmt.modules.facility_branch.constants;

public class BranchConst {

    // Table Name
    public static final String TBL_FACILITY_BRANCH = "facility_branch";

    // Primary Identifier
    public static final String COL_BRANCH_ID = "branch_id";

    // Foreign Keys
    public static final String COL_FACILITY_ID = "facility_id";

    // Basic Info
    public static final String COL_TYPE = "fbrn_type";
    public static final String COL_NAME = "fbrn_name";
    public static final String COL_LOGO = "fbrn_logo";

    // Address
    public static final String COL_ADDRESS_LINE1 = "fbrn_address_line1";
    public static final String COL_ADDRESS_LANDMARK = "fbrn_address_landmark";
    public static final String COL_CITY = "fbrn_city";
    public static final String COL_STATE = "fbrn_state";
    public static final String COL_PINCODE = "fbrn_pincode";
    public static final String COL_COUNTRY = "fbrn_country";

    // Contact Info
    public static final String COL_CONTACT_NUMBER = "fbrn_contact_number";
    public static final String COL_WEBSITE = "fbrn_website";
    public static final String COL_EMAIL = "fbrn_email";

    // Data Lengths
    public static final int NAME_MAX_LENGTH = 200;
}