package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptPaymentConst {
    // Table Name
    public static final String TBL_APPT_PAYMENT = "appointment_payment";

    // Column Names
    public static final String COL_APPT_PAYMENT_ID = "appointment_payments_id";
    public static final String COL_APPT_PAYMENT_UID = "appt_payment_uid";//TODO
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_STATUS = "appy_payment_status";
    public static final String COL_TOTAL_AMOUNT = "appy_payment_amount";
    public static final String COL_PG_REF_ID = "appy_payment_reference";

    //    25Nov2025 Arpitha
    public static final String COL_APPY_PAYMENT_MODE = "appy_payment_mode";
    public static final String COL_APPY_TYPA = "appy_type";
    public static final String COL_APPY_PAYMENT_TRANSACTIONAT = "appy_payment_transactionat";
    public static final String COL_APPY_REFUND_REFERENCE = "appy_refund_reference";
    public static final String COL_APPY_REFUND_AMOUNT = "appy_refund_amount";
    public static final String COL_APPY_REFUND_REASON = "appy_refund_reason";
    public static final String COL_APPY_REFUND_STATUS = "appy_refund_status";
    public static final String COL_APPY_REFUND_STATUS_FAILEDREASON = "appy_refund_status_failedreason";
    public static final String COL_APPY_REFUND_TRANSACTIONAT = "appy_refund_transactionat";


    // Length Constants
    public static final int APPT_PAYMENT_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 50;
    public static final int PG_REF_ID_MAX_LEN = 255;
}
