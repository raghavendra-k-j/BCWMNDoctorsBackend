package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants;

/**
 * Code Review: COMPLETED
 */
public final class FacilityConst {

    private FacilityConst() {
    }

    public static final String TBL_FACILITY = "facility";

    // Primary Key
    public static final String COL_FACILITY_ID = "facility_id";

    // Basic Info
    public static final String COL_NAME = "fcty_name";
    public static final String COL_BRAND_NAME = "fcty_brand_name";

    public static final String COL_TYPE = "fcty_type";
    public static final String COL_LOGO = "fcty_logo";

    // Address
    public static final String COL_ADDRESS_LINE1 = "fcty_address_line1";
    public static final String COL_ADDRESS_LANDMARK = "fcty_address_landmark";
    public static final String COL_CITY = "fcty_city";
    public static final String COL_STATE = "fcty_state";
    public static final String COL_PINCODE = "fcty_pincode";
    public static final String COL_COUNTRY = "fcty_country";

    // Contact Info
    public static final String COL_CONTACT_NUMBER = "fcty_contact_number";
    public static final String COL_WEBSITE = "fcty_website";
    public static final String COL_EMAIL = "fcty_email";

    // Additional Info
    public static final String COL_ABBREVATION = "fcty_abbrevation";
    public static final String COL_PRINTABLE_NAME = "fcty_printablename";
    public static final String COL_TELECONSULTATION_PHONE = "fcty_teleconsultation_phone";

    // Max Lengths (Matched to DB Schema)
    public static final int NAME_MAX_LEN = 200;
    public static final int BRAND_NAME_MAX_LEN = 50;
    public static final int ABBREVATION_MAX_LEN = 20;
    public static final int PRINTABLE_NAME_MAX_LEN = 20;
}