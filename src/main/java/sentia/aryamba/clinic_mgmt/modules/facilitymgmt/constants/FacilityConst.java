package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants;

public final class FacilityConst {

    private FacilityConst() {}

    // Table Name
    public static final String TBL_FACILITY = "facility";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_CODE = "code";
    public static final String COL_NAME = "name";
    public static final String COL_TYPE = "type";
    public static final String COL_LOGO_URL = "logo_url";
    public static final String COL_ADDRESS_LINE1 = "address_line1";
    public static final String COL_ADDRESS_LANDMARK = "address_landmark";
    public static final String COL_CITY = "city";
    public static final String COL_STATE = "state";
    public static final String COL_PINCODE = "pincode";
    public static final String COL_COUNTRY = "country";
    public static final String COL_CONTACT_NUMBER = "contact_number";
    public static final String COL_WEBSITE = "website";
    public static final String COL_EMAIL = "email";

    // Column Keys
    public static final String UK_FACILITY_CODE = "uk_facility_code";


    // Length Constants
    public static final int NAME_MAX_LEN = 150;
    public static final int TYPE_MAX_LEN = 50;
    public static final int CODE_MAX_LEN = 32;

}

