package sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants;

public final class PatientConst {

    private PatientConst() {
    }

    // Table Name
    public static final String TBL_PATIENT = "patient";

    // Column Names
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";

    // Patient Number
    public static final String COL_HOSPITAL_NO = "hospital_no";

    // Basic Info
    public static final String COL_NAME = "name";
    public static final String COL_DOB = "dob";
    public static final String COL_AGE = "age";
    public static final String COL_PROFILE_PICTURE_URL = "profile_picture_url";
    public static final String COL_OCCUPATION = "occupation";

    // Contact
    public static final String COL_PHONE = "phone_primary";//13Nov2025 Arpitha - change phone to phone_primary
    public static final String COL_PHONE_SECONDARY = "phone_secondary";
    public static final String COL_WHATSAPP_NO = "whatsapp_no";
    public static final String COL_EMAIL = "email";

    // Address
    public static final String COL_ADDRESS_LINE_1 = "address_line_1";
    public static final String COL_ADDRESS_LINE_2 = "address_line_2";
    public static final String COL_CITY = "city";
    public static final String COL_STATE = "state";
    public static final String COL_COUNTRY = "country";
    public static final String COL_PINCODE = "pincode";

    // Blood Information & Vitals
    public static final String COL_BLOOD_GROUP = "blood_group";
    public static final String COL_BLOOD_RH_FACTOR = "blood_rh_factor";
    public static final String COL_HEIGHT = "height";
    public static final String COL_WEIGHT = "weight";

    // Husband Info
    public static final String COL_HUSBAND_NAME = "husband_name";
    public static final String COL_HUSBAND_AGE = "husband_age";
    public static final String COL_HUSBAND_OCCUPATION = "husband_occupation";
    public static final String COL_HUSBAND_BLOOD_GROUP = "husband_blood_group";
    public static final String COL_HUSBAND_BLOOD_RH_FACTOR = "husband_blood_rh_factor";

    // Emergency Contact
    public static final String COL_EMERGENCY_CONTACT_NAME = "emergency_contact_name";
    public static final String COL_EMERGENCY_CONTACT_RELATIONSHIP = "emergency_contact_relationship";
    public static final String COL_EMERGENCY_CONTACT_PHONE = "emergency_contact_phone";

    // Health & Clinical Info
    public static final String COL_ALLERGIES = "allergies";
    public static final String COL_RISK_FACTORS = "risk_factors";
    public static final String COL_PLAN_OF_MANAGEMENT = "plan_of_management";
    public static final String COL_BASIC_COMMENTS = "basic_comments";
    public static final String COL_HAS_RISKS = "has_risks";

    //    13Nov2025 Arpitha
    public static final String COL_PREGNANCY_STATUS = "pregnancy_status";
    public static final String COL_MENSTRUAL_CYCLE = "menstrual_cycle";
    public static final String COL_CONSULTANT_INCHARGE = "consultant_incharge";

    // Authentication
    public static final String COL_PASSWORD_HASH = "password_hash";
    public static final String COL_IS_INIT_PASSWORD_CHANGED = "is_init_password_changed";


    // Length Constants - ONLY declare those NOT already present in EntityConst
    public static final int HOSPITAL_NO_MAX_LEN = 20;
    public static final int CONSULTANT_INCHARGE_MAX_LEN = 100;
    public static final int EMERGENCY_CONTACT_RELATIONSHIP_MAX_LEN = 50;

    public static final int RISK_FACTORS_MAX_LEN = 1000;
    public static final int PLAN_OF_MANAGEMENT_MAX_LEN = 1000;
    public static final int BASIC_COMMENTS_MAX_LEN = 1000;
}