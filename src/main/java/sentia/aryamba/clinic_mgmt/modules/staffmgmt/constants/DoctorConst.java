package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class DoctorConst {

    private DoctorConst() {
    }

    // Table Name
    public static final String TBL_DOCTOR = "doctor_details";

    // Column Names
    public static final String COL_DOCTOR_ID = "doctor_id";

    public static final String COL_SPECIALITY = "ddet_speciality";
    public static final String COL_QUALIFICATION = "ddet_qualification";
    public static final String COL_REGISTRATION_NO = "ddet_medical_registration_no";
    public static final String COL_REGISTRATION_CERTIFICATE_URL = "ddet_medical_certificate_url";

    public static final String COL_CAREER_START_DATE = "ddet_career_start_date";
    public static final String COL_FACILITY_JOIN__DATE = "ddet_facility_join_date";
    public static final String COL_YEARS_OF_EXPERIENCE = "ddet_overall_years_of_experience";
    public static final String COL_DIGITAL_SIGNATURE_URL = "ddet_digital_signature_url";
    public static final String COL_DOCTOR_PROFILE_COMPLETED = "ddet_doctor_profile_completed";
    public static final String COL_DOCTOR_PROFILE_SETUP_SKIPPED_AT = "ddet_doctor_profile_setup_skipped_at";

    //    25Nov2025 Arpitha  - new column
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_DDET_OVERALL_EXPERIENCE = "ddet_overall_years_of_experience";
    public static final String COL_DDET_ONLINE_CONSULTATION_FEE = "online_consultation_fee";
    public static final String COL_DDET_OFFLINE_CONSULTATION_FEE = "offline_consultation_fee";
    public static final String COL_DDET_FACEBOOK_LINK = "ddet_facebook_link";
    public static final String COL_DDET_LINKEDIN_LINK = "ddet_linkedin_link";


    // Lengths
    public static final int SPECIALITY_MAX_LEN = 150;
    public static final int QUALIFICATION_MAX_LEN = 150;
    public static final int REGISTRATION_NO_MAX_LEN = 100;
}
