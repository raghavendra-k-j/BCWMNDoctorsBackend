package sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants;

public final class PatientConst {

    private PatientConst() {}

    // Table Name
    public static final String TBL_PATIENT = "patient";

    // Column Names
    public static final String COL_ID = "id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id"; 
    public static final String COL_NAME = "name";
    public static final String COL_PHOTO_URL = "photo_url";
    public static final String COL_HOSPITAL_NO = "hospital_no";
    public static final String COL_DOB = "dob";
    public static final String COL_AGE = "age";
    public static final String COL_OCCUPATION = "occupation";
    public static final String COL_ADDRESS_LINE1 = "address_line1";
    public static final String COL_ADDRESS_LINE2 = "address_line2";
    public static final String COL_PINCODE = "pincode";
    public static final String COL_CITY = "city";
    public static final String COL_STATE = "state";
    public static final String COL_COUNTRY = "country";
    public static final String COL_PHONE_PRIMARY = "phone_primary";
    public static final String COL_PHONE_SECONDARY = "phone_secondary";
    public static final String COL_WHATSAPP_NO = "whatsapp_no";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_TAC_ACCEPT = "tac_accept";
    public static final String COL_TAC_ACCEPTED_AT = "tac_accepted_at";

    // Column Keys
    public static final String UK_PATIENT_EMAIL = "uk_patient_email";

    public static final String FK_PATIENT_FACILITY = "fk_patient_facility";
    public static final String FK_PATIENT_BRANCH = "fk_patient_branch";

    // Length Constants
    public static final int HOSPITAL_NO_MAX_LEN = 20;
    public static final int OCCUPATION_MAX_LEN = 40;

}