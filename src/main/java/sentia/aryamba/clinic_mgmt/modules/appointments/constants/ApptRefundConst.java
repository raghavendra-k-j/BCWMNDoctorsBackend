package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Constants for the appointment refund table and columns.
 */
public final class ApptRefundConst {

    private ApptRefundConst() {
    }

    // Table Name
    public static final String TBL_APPT_REFUND = "appointment_refund";

    // Primary Key
    public static final String COL_REFUND_ID = "refund_id";
    public static final String COL_REFUND_UID = "refund_uid";

    // Foreign Keys
    public static final String COL_APPOINTMENT_ID = "appointment_id";
    public static final String COL_APPT_PAYMENT_ID = "appt_payment_id";
    public static final String COL_FACILITY_ID = "facility_id";

    // Refund Details
    public static final String COL_REFUND_AMOUNT = "refund_amount";
    public static final String COL_REFUND_REASON = "refund_reason";

    // Status Tracking
    public static final String COL_STATUS = "status";
    public static final String COL_PG_REFUND_ID = "pg_refund_id";
    public static final String COL_PG_STATUS = "pg_status";
    public static final String COL_PG_RESPONSE_JSON = "pg_response_json";

    // Processing Metadata
    public static final String COL_ATTEMPTS = "attempts";
    public static final String COL_NEXT_RETRY_AT = "next_retry_at";
    public static final String COL_LAST_ATTEMPTED_AT = "last_attempted_at";
    public static final String COL_PROCESSED_AT = "processed_at";
    public static final String COL_FAILED_REASON = "failed_reason";

    // Initiated By
    public static final String COL_INITIATED_BY_STAFF_ID = "initiated_by_staff_id";
    public static final String COL_INITIATED_BY_PATIENT_ID = "initiated_by_patient_id";

    // Data Length Constants
    public static final int REFUND_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 20;
    public static final int PG_REFUND_ID_MAX_LEN = 100;
    public static final int PG_STATUS_MAX_LEN = 50;
    public static final int REFUND_REASON_MAX_LEN = 500;

    // Processing Constants
    public static final int MAX_RETRY_ATTEMPTS = 5;
    public static final int BASE_RETRY_DELAY_MINUTES = 5;
}
