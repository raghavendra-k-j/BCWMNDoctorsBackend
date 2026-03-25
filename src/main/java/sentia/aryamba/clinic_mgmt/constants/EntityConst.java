package sentia.aryamba.clinic_mgmt.constants;

public class EntityConst {

    // Email
    public static final int EMAIL_MIN_LEN = 5;
    public static final int EMAIL_MAX_LEN = 60;

    // Phone
    public static final int PHONE_MIN_LEN = 7;
    public static final int PHONE_MAX_LEN = 15;
    public static final int PHONE_CC_MAX_LEN = 3;
    public static final int PHONE_IND_NUMBER_LEN = 10;

    // Person Names
    public static final int PERSON_FULL_NAME_MAX_LEN = 100;
    public static final int PERSON_NAME_PART_MIN_LEN = 1;
    public static final int PERSON_NAME_PART_MAX_LEN = 50;

    // Address
    public static final int ADDRESS_LINE_MIN_LEN = 5;
    public static final int ADDRESS_LINE_MAX_LEN = 200;
    public static final int ADDRESS_LANDMARK_MIN_LEN = 5;
    public static final int ADDRESS_LANDMARK_MAX_LEN = 200;

    // Location
    public static final int CITY_NAME_MIN_LEN = 2;
    public static final int CITY_NAME_MAX_LEN = 100;
    public static final int STATE_NAME_MIN_LEN = 2;
    public static final int STATE_NAME_MAX_LEN = 100;
    public static final int COUNTRY_NAME_MIN_LEN = 2;
    public static final int COUNTRY_NAME_MAX_LEN = 50;
    public static final int PINCODE_LEN = 6;
    public static final int PINCODE_MIN_LEN = 5;
    public static final int PINCODE_MAX_LEN = 6;

    // Web/URLs
    public static final int WEBSITE_MIN_LEN = 5;
    public static final int WEBSITE_MAX_LEN = 120;
    public static final int IMAGE_URL_MAX_LEN = 255;
    public static final int FILE_URL_MAX_LEN = 255;

    // Identity / Auth (common)
    public static final int UID_LEN = 32; // UUID (hex) without hyphens
    public static final int PASSWORD_HASH_MAX_LEN = 255;
    public static final int USERNAME_MIN_LEN = 2;
    public static final int USERNAME_MAX_LEN = 40;

    // Common Audit Column Names
    public static final String COL_CREATED_BY = "created_by";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_CREATED_BY_USER_TYPE = "created_by_user_type";
    public static final String COL_UPDATED_BY = "updated_by";
    public static final String COL_UPDATED_AT = "updated_at";
    public static final String COL_UPDATED_BY_USER_TYPE = "updated_by_user_type";

    public static final String COL_CONSENT_ACCEPTED = "tac_accepted";
    public static final String COL_CONSENT_ACCEPTED_VERSION = "tac_accepted_version";
    public static final String COL_CONSENT_ACCEPTED_AT = "tac_accepted_at";
    public static final String COL_CONSENT_ACCEPTED_META_DATA = "tac_accepted_meta_data";

    // Common Status Columns
    public static final String COL_IS_ACTIVE = "is_active";
    public static final String COL_ACTIVATED_AT = "activated_at";
    public static final String COL_INACTIVATED_AT = "inactivated_at";
    public static final String COL_INACTIVATED_REASON = "inactivated_reason";
    public static final String COL_VERSION = "version";

    // Common Length Constraints
    public static final int INACTIVE_REASON_MAX_LEN = 150;
    public static final int AUDIT_USERNAME_MAX_LEN = 120;
    public static final int PASSWORD_MIN_LEN = 8;
    public static final int PASSWORD_MAX_LEN = 20;

    public static final int OCCUPATION_MAX_LEN = 100;

    // Amount
    public static final int AMOUNT_MAX_PRECISION = 10;
    public static final int AMOUNT_MAX_SCALE = 2;
    public static final int LOGIN_IDENTIFIER_MAX_LEN = 60;

    // Request Metadata
    public static final int IP_ADDRESS_MAX_LEN = 45;
    public static final int USER_AGENT_MAX_LEN = 500;
    public static final int USER_ID_MAX_LEN = 20;
}