package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Constants for Appointment Cancellation and Refund Tracking.
 * Prefixes:
 * - ID/FK: Standard naming (e.g., appointment_id)
 * - Attributes: apcl_
 * * Code Review: COMPLETED
 */
public class ApptCancellationConst {

    // Table Name
    public static final String TBL_APPT_CANCELLATION = "appointment_cancellation";

    // Primary and Foreign Keys
    public static final String COL_APPT_CANCELLATION_ID = "appointment_cancellation_id";
    public static final String COL_APPT_ID = "appointment_id";

    // Cancellation Details
    public static final String COL_APPT_CANCELLATION_REASON_CODE = "appt_cancellation_reason_code";
    public static final String COL_CANCELLATION_REASON = "apcl_cancellation_reason";
    public static final String COL_CANCELLED_AT = "apcl_cancelled_at";
    public static final String COL_IS_SYSTEM_INITIATED = "apcl_is_system_initiated";
    public static final String COL_CANCELLED_BY_USER_TYPE = "apcl_cancelled_by_user_type";
    public static final String COL_CANCELLED_BY = "apcl_cancelled_by";

    // Refund Policy & Calculation
    public static final String COL_REFUND_TIER = "apcl_refund_tier";
    public static final String COL_REFUND_PERCENTAGE = "apcl_refund_percentage";
    public static final String COL_CALCULATED_REFUND_AMOUNT = "apcl_calculated_refund_amount";
    public static final String COL_REFUND_AMOUNT = "apcl_refund_amount";
    public static final String COL_PG_FEE_ABSORBED = "apcl_pg_fee_absorbed";

    // Refund Status & Logic
    public static final String COL_REFUND_STATUS = "apcl_refund_status";
    public static final String COL_REFUND_INELIGIBLE_REASON = "apcl_refund_ineligible_reason";
    public static final String COL_REFUND_MODE = "apcl_refund_mode";
    public static final String COL_APPT_PG_REFUND_ID = "apcl_pg_refund_id";
    public static final String COL_REFUNDED_AT = "apcl_refunded_at";

    // Constraints
    public static final int CANCELLATION_REASON_MAX_LENGTH = 500;
}
