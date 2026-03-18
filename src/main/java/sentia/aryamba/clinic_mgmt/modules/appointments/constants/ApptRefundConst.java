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
    public static final String COL_PG_REFUND_ID = "aprf_pg_refund_id";
    public static final String COL_STATUS = "aprf_status";

    // Payment Information
    public static final String COL_REFUND_TIER = "aprf_refund_tier";
    public static final String COL_REFUND_PERCENTAGE = "aprf_refund_percentage";
    public static final String COL_CALCULATED_REFUND_AMOUNT = "aprf_calculated_refund_amount";
    public static final String COL_FINAL_REFUND_AMOUNT = "aprf_final_refund_amount";
    public static final String COL_AMOUNT_EDITED_REASON = "aprf_amount_edited_reason";


    // Data Length Constants
    public static final int STATUS_MAX_LEN = 20;
    public static final int REFUND_TIER_MAX_LEN = 10;
    public static final int AMOUNT_EDITED_REASON_MAX_LEN = 500;
}
