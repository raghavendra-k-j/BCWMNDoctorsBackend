package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants;

public final class FacilityConst {

    private FacilityConst() {
    }

    public static final String TBL_FACILITY = "facility";

    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_FACILITY_CODE = "facility_code";
    public static final String COL_NAME = "name";
    public static final String COL_TYPE = "type";
    public static final String COL_LOGO_URL = "logo_url";
    public static final String COL_ADDRESS_LINE1 = "address_line1";
    public static final String COL_ADDRESS_LANDMARK = "address_landmark";
    public static final String COL_CITY = "city";
    public static final String COL_STATE = "state";
    public static final String COL_PINCODE = "pincode";
    public static final String COL_COUNTRY = "country";
    public static final String COL_CONTACT_NUMBER = "phone";
    public static final String COL_EMAIL = "email";
    public static final String COL_WEBSITE = "website";
    public static final String COL_TELECONSULTATION_PHONE = "teleconsultation_phone";

    public static final int NAME_MAX_LEN = 150;
    public static final int TYPE_MAX_LEN = 50;
    public static final int FACILITY_CODE_MAX_LEN = 32;
}
