package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptPaymentConst {
    // Table Name
    public static final String TBL_APPT_PAYMENT = "appt_payment";

    // Column Names
    public static final String COL_APPT_PAYMENT_ID = "appt_payment_id";
    public static final String COL_APPT_PAYMENT_UID = "appt_payment_uid";
    public static final String COL_APPT_ID = "appt_id";
    public static final String COL_STATUS = "status";
    public static final String COL_TOTAL_AMOUNT = "total_amount";
    public static final String COL_PG_REF_ID = "pg_ref_id";

    // Length Constants
    public static final int APPT_PAYMENT_UID_MAX_LEN = 32;
    public static final int STATUS_MAX_LEN = 50;
    public static final int PG_REF_ID_MAX_LEN = 255;
}
