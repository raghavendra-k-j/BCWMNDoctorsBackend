package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Code Review: COMPLETED
 */
public class ApptPaymentConst {

    // Table Name
    public static final String TBL_APPT_PAYMENT = "appointment_payment";

    // Column Names
    public static final String COL_APPT_PAYMENT_ID = "appointment_payment_id";
    public static final String COL_APPT_ID = "appointment_id";

    public static final String COL_STATUS = "appy_payment_status";

    public static final String COL_TOTAL_AMOUNT = "appy_total_amount";
    public static final String COL_PG_FEE = "appy_pg_fee";
    public static final String COL_NET_AMOUNT = "appy_net_amount";
    public static final String COL_REFUNDED_AMOUNT = "appy_refunded_amount";


    public static final String COL_ACCEPT_STATUS = "appy_accept_status";

    public static final String COL_IS_PAYMENT_RECEIVED = "appy_is_payment_received";
    public static final String COL_IS_PAYMENT_APPROVED = "appy_is_payment_approved";
    public static final String COL_IS_PAYMENT_RECEIVED_POST_CANCEL = "appy_is_payment_received_post_cancel";

    public static final String COL_PG_ORDER_ID = "appy_pg_order_id";
    public static final String COL_PG_PAYMENT_ID = "appy_pg_payment_id";
    public static final String COL_LAST_PG_SYNCED_AT = "appy_last_pg_synced_at";
    public static final String COL_PAID_AT = "appy_paid_at";

    // Human Review Tracking
    public static final String COL_NEEDS_HUMAN_REVIEW = "appy_needs_human_review";
    public static final String COL_HUMAN_REVIEW_REASON = "appy_human_review_reason";

    // Length Constants
    public static final int PG_ORDER_ID_MAX_LEN = 64;
    public static final int PG_PAYMENT_ID_MAX_LEN = 64;
}
