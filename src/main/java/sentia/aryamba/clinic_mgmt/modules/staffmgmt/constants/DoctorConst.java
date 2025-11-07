package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class DoctorConst {

    private DoctorConst() {
    }

    // Table Name
    public static final String TBL_DOCTOR = "facility_doctor";

    // Column Names
    public static final String COL_STAFF_ID = "staff_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";

    public static final String COL_SPECIALITY = "speciality";
    public static final String COL_QUALIFICATION = "qualification";
    public static final String COL_REGISTRATION_NO = "registration_no";
    public static final String COL_REGISTRATION_CERTIFICATE_URL = "registration_certificate_url";

    public static final String COL_CAREER_START_DATE = "career_start_date";
    public static final String COL_JOIN_DATE = "join_date";
    public static final String COL_YEARS_OF_EXPERIENCE = "years_of_experience";
    public static final String COL_DIGITAL_SIGNATURE_URL = "digital_signature_url";

    // Lengths
    public static final int SPECIALITY_MAX_LEN = 150;
    public static final int QUALIFICATION_MAX_LEN = 150;
    public static final int REGISTRATION_NO_MAX_LEN = 100;
}
