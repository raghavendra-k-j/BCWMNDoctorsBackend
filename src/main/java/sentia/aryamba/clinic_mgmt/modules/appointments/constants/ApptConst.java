package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptConst {
    // Table Name
    public static final String TBL_APPOINTMENT = "appointment";

    // Column Names
    public static final String COL_APPT_ID = "appt_id";
    public static final String COL_APPT_CODE = "appt_code";
    public static final String COL_APPT_UID = "appt_uid";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_SLOT_ID = "slot_id";
    public static final String COL_STATUS = "status";
    public static final String COL_TOTAL_AMOUNT = "total_amount";
    public static final String COL_APPT_PAYMENT_ID = "appt_payment_id";
    public static final String COL_CONSULTATION_TYPE = "consultation_type";
    public static final String COL_REASON = "reason";
    public static final String COL_SYMPTOMS = "symptoms";
    public static final String COL_NOTES = "notes";

    // Length Constants
    public static final int APPT_CODE_MAX_LEN = 32;
    public static final int APPT_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 50;
    public static final int CONSULTATION_TYPE_MAX_LENGTH = 50;
    public static final int REASON_MAX_LENGTH = 500;
    public static final int SYMPTOMS_MAX_LENGTH = 500;
}
