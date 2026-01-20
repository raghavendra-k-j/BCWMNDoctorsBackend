package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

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

    public static final String COL_IS_PAYMENT_RECEIVED_POST_CANCEL = "appy_is_payment_received_post_cancel";

    public static final String COL_PG_ORDER_ID = "appy_pg_order_id";
    public static final String COL_PG_PAYMENT_ID = "appy_pg_payment_id";

    // Length Constants
    public static final int PG_ORDER_ID_MAX_LEN = 64;
    public static final int PG_PAYMENT_ID_MAX_LEN = 64;
}
