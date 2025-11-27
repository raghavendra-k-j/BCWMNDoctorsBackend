package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants;

public final class FacilityConst {

    private FacilityConst() {
    }

    public static final String TBL_FACILITY = "facility";

    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_FACILITY_CODE = "fcty_code";//TODO
    public static final String COL_NAME = "fcty_name";
    public static final String COL_TYPE = "fcty_type";
    public static final String COL_LOGO_URL = "fcty_logo";
    public static final String COL_ADDRESS_LINE1 = "fcty_address_line1";
    public static final String COL_ADDRESS_LANDMARK = "fcty_address_landmark";
    public static final String COL_CITY = "fcty_city";
    public static final String COL_STATE = "fcty_state";
    public static final String COL_PINCODE = "fcty_pincode";
    public static final String COL_COUNTRY = "fcty_country";
    public static final String COL_CONTACT_NUMBER = "fcty_contact_number";
    public static final String COL_EMAIL = "fcty_email";
    public static final String COL_WEBSITE = "fcty_website";
    public static final String COL_TELECONSULTATION_PHONE = "fcty_teleconsultation_phone";//TODO

    public static final String COL_FCTY_ABBREVATION = "fcty_abbrevation";
    public static final String COL_FCTY_PRINTABLENAME = "fcty_printablename";
    public static final String COL_FCTY_LATITUDE = "fcty_latitude";
    public static final String COL_FCTY_LONGITUDE = "fcty_longitude";

    public static final int NAME_MAX_LEN = 150;
    public static final int TYPE_MAX_LEN = 50;
    public static final int FACILITY_CODE_MAX_LEN = 32;
}
