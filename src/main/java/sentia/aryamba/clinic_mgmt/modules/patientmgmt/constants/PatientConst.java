package sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants;

public final class PatientConst {

    private PatientConst() {
    }

    // Table Name
    public static final String TBL_PATIENT = "patient";

    // Column Names
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_FACILITY_ID = "facility_id";//TODO - to be removed - Bindu
    public static final String COL_BRANCH_ID = "branch_id";

    public static final String COL_REG_MODE = "pati_reg_mode";


    // Patient Number
    public static final String COL_HOSPITAL_NO = "pati_hospital_no";

    // Basic Info
    public static final String COL_SALUTATION = "pati_salutation";
    public static final String COL_NAME = "pati_name";
    public static final String COL_DOB = "pati_dob";
    public static final String COL_AGE_YEARS = "pati_age_in_years";
    public static final String COL_AGE_MONTHS = "pati_age_in_months";

    public static final String COL_PROFILE_PICTURE_URL = "pati_profile_picture_url";
    public static final String COL_OCCUPATION = "pati_occupation";

    // Contact
    public static final String COL_PHONE = "pati_phone_primary";//13Nov2025 Arpitha - change phone to phone_primary
    public static final String COL_PHONE_SECONDARY = "pati_phone_secondary";
    public static final String COL_WHATSAPP_NO = "pati_whatsapp_no";
    public static final String COL_EMAIL = "pati_email";

    // Address
    public static final String COL_ADDRESS_LINE_1 = "pati_address_line_1";
    public static final String COL_ADDRESS_LINE_2 = "pati_address_line_2";
    public static final String COL_CITY = "pati_city";
    public static final String COL_STATE = "pati_state";
    public static final String COL_COUNTRY = "pati_country";
    public static final String COL_PINCODE = "pati_pincode";

    // Blood Information & Vitals
    public static final String COL_BLOOD_GROUP = "pati_blood_group";
    public static final String COL_BLOOD_RH_FACTOR = "pati_blood_rh_factor";
//    public static final String COL_HEIGHT = "height";
//    public static final String COL_WEIGHT = "weight";

    // Husband Info
    public static final String COL_HUSBAND_NAME = "pati_husband_name";
    //    public static final String COL_HUSBAND_AGE = "pati_husband_age";
    public static final String COL_HUSBAND_OCCUPATION = "pati_husband_occupation";
    public static final String COL_HUSBAND_BLOOD_GROUP = "pati_husband_blood_group";
    public static final String COL_HUSBAND_BLOOD_RH_FACTOR = "pati_husband_blood_rh_factor";

    // Emergency Contact
    public static final String COL_EMERGENCY_CONTACT_NAME = "pati_emergency_contact_name";
    public static final String COL_EMERGENCY_CONTACT_RELATIONSHIP = "pati_emergency_contact_relationship";
    public static final String COL_EMERGENCY_CONTACT_PHONE = "pati_emergency_contact_phone";

    // Health & Clinical Info
//    public static final String COL_ALLERGIES = "allergies";
    public static final String COL_RISK_FACTORS = "pati_risk_factors";
    public static final String COL_PLAN_OF_MANAGEMENT = "pati_plan_of_management";
    public static final String COL_BASIC_COMMENTS = "pati_basic_comments";
    public static final String COL_HAS_RISKS = "pati_has_risks";

    //    13Nov2025 Arpitha
    public static final String COL_PREGNANCY_STATUS = "pati_pregnancy_status";
    public static final String COL_MENSTRUAL_CYCLE = "pati_menstrual_cycle";
    public static final String COL_MARRIAGE_STATUS = "pati_marital_status";
    public static final String COL_CONSULTANT_INCHARGE = "pati_consultant_incharge";

    // Authentication
    public static final String COL_PASSWORD_HASH = "pati_password_hash";
    public static final String COL_INIT_PASSWORD_CHANGED = "pati_init_password_changed";
    public static final String COL_PHONE_VERIFIED = "pati_is_phone_verified";
    public static final String COL_PHONE_VERIFIED_AT = "pati_phone_verified_at";
    public static final String COL_PHONE_VERIFICATION_SKIPPED_AT = "pati_phone_verification_skipped_at";

    public static final String COL_EMAIL_VERIFIED = "pati_is_email_verified";
    public static final String COL_EMAIL_VERIFIED_AT = "pati_email_verified_at";
    public static final String COL_EMAIL_VERIFICATION_SKIPPED_AT = "pati_email_verification_skipped_at";

    public static final String COL_ACCOUNT_SETUP_COMPLETED = "account_setup_completed";
    public static final String COL_ONBOARDING_COMPLETED = "onboarding_completed";

    public static final String COL_AUTHORIZE = "pati_authorize";
    public static final String COL_AGREE = "pati_agree";
    public static final String COL_ACCOUNT_CREATED_BY = "pati_account_created_by";
    public static final String COL_REGDATE = "pati_regdate";
    public static final String COL_REGTIME = "pati_regtime";


    // Length Constants - ONLY declare those NOT already present in EntityConst
    public static final int PATIENT_ID_MAX_LEN = 20;
    public static final int HOSPITAL_NO_MAX_LEN = 20;
    public static final int CONSULTANT_INCHARGE_MAX_LEN = 100;
    public static final int EMERGENCY_CONTACT_RELATIONSHIP_MAX_LEN = 50;

    public static final int RISK_FACTORS_MAX_LEN = 1000;
    public static final int PLAN_OF_MANAGEMENT_MAX_LEN = 1000;
    public static final int BASIC_COMMENTS_MAX_LEN = 1000;
}