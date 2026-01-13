package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Constants for the appointment refund table and columns.
 */
public final class ApptRefundConst {

    private ApptRefundConst() {
    }

    // Table Name
    public static final String TBL_APPT_REFUND = "appointment_refund";

    // Core Columns
    public static final String COL_APP_REFUND_ID = "appointment_refund_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_APPT_PAYMENT_ID = "appointment_payment_id";
    public static final String COL_REFUND_UID = "refund_uid";

    // Refund Details
    public static final String COL_REFUND_AMOUNT = "refund_amount";

    // Status Tracking
    public static final String COL_STATUS = "status";
    public static final String COL_PG_REFUND_REF_ID = "pg_refund_ref_id";

    // Data Length Constants
    public static final int REFUND_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 20;
}
