package sentia.aryamba.clinic_mgmt.modules.patientreports.constants;

public class PatientUploadedReportConstants {

    private PatientUploadedReportConstants() {}

    // ---------- TABLE ----------
    public static final String TABLE_NAME = "patient_uploaded_report";

    // ---------- COLUMNS ----------
    public static final String COL_ID = "patient_uploaded_report_id";

    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_APPOINTMENT_ID = "appointment_id";
    public static final String COL_VISIT_ID ="visit_id";
    public static final String COL_VISIT_TYPE ="visit_type";


    public static final String COL_REPORT_TYPE = "purp_report_type";
    public static final String COL_REPORT_NAME ="purp_report_name";
    public static final String COL_REPORT_URL ="purp_report_url";
    public static final String COL_REPORT_DONE_AT ="purp_report_done_at";
    public static final String COL_REPORT_DONE_LOCATION ="purp_report_done_location";

    public static final String COL_REPOT_FACILITYNAME = "purp_report_done_facilityname";
    public static final String COL_DESCRIPTION = "purp_description";

    public static final String COL_REVIEWED_BY_DOCTOR_ID = "doctor_id";
    public static final String COL_REVIEWED_AT = "purp_reviewed_at";
    public static final String COL_DOCTOR_COMMENTS ="purp_doctor_comments";
    public static final String COL_REPORT_ORIGINAL_NAME ="purp_report_original_name";

}
