package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptPaymentConst {
    // Table Name
    public static final String TBL_APPT_PAYMENT = "appointment_payment";

    // Column Names
    public static final String COL_APPT_PAYMENT_ID = "appointment_payments_id";
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_APPT_PAYMENT_UID = "appt_payment_uid";
    public static final String COL_STATUS = "appy_payment_status";
    public static final String COL_TOTAL_AMOUNT = "appy_payment_amount";
    public static final String COL_PG_ORDER_ID = "appy_payment_reference";
    public static final String COL_PG_PAYMENT_ID = "pg_payment_id";

    // Length Constants
    public static final int PG_PAYMENT_ID_MAX_LEN = 64;
    public static final int APPT_PAYMENT_UID_MAX_LEN = 32;
    public static final int PG_REF_ID_MAX_LEN = 255;
}
