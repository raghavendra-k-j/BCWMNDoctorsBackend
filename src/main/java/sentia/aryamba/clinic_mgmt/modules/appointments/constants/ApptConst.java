package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptConst {
    // Table Name
    public static final String TBL_APPOINTMENT = "appointment";

    // Column Names
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_branch_id = "branch_id";//24Nov2025 Arpitha
    public static final String COL_APPT_CODE = "apts_code";//TODO
    public static final String COL_APPT_UID = "apts_uid";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_SLOT_ID = "doctor_timeslots_id";

    //24Nov2025 Arpitha
    public static final String COL_APTS_DATE = "apts_date";
    public static final String COL_APTS_START = "apts_start";
    public static final String COL_APTS_END = "apts_end";
    public static final String COL_APTS_FEE_COLLECTED = "apts_fee_collected";
    public static final String COL_APTS_DISCOUNT = "apts_discount";
    public static final String COL_APTS_PAYMENT_STATUS = "apts_payment_status";
    public static final String COL_APTS_PAYMENT_REFERENCE = "apts_payment_reference";
    public static final String COL_APTS_MEETING_LINK = "apts_meeting_link";
    public static final String COL_MEEDTING_ID = "apts_meeting_id";
    public static final String COL_ACCESS_TOKEN = "apts_access_token";
    public static final String COL_MEETING_EXPIRY = "apts_meeting_expiry";


    public static final String COL_STATUS = "apts_status";
    public static final String COL_CONSULTATION_MODE = "apts_consultation_mode";
    public static final String COL_CLINICAL_CATEGORY_ID = "apts_clinical_category_id";
    public static final String COL_TOTAL_AMOUNT = "apts_total_amount";//TODO - to be removed
//    public static final String COL_APPT_PAYMENT_ID = "appt_payment_id";
    public static final String COL_CONSULTATION_TYPE = "apts_consultation_type";
    public static final String COL_REASON = "apts_reason_for_visit";
    public static final String COL_SYMPTOMS = "apts_symptoms";//TODO - to be removed
    public static final String COL_NOTES = "apts_notes";



    // Length Constants
    public static final int APPT_CODE_MAX_LEN = 32;
    public static final int APPT_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 50;
    public static final int CONSULTATION_TYPE_MAX_LENGTH = 50;
    public static final int REASON_MAX_LENGTH = 500;
    public static final int SYMPTOMS_MAX_LENGTH = 500;
}
