package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptCancellationReasonConst {

    // Known reason codes
    public static final String REASON_CODE_OTHER = "OTHER";
    public static final String REASON_CODE_UNPAID_AUTO_CANCEL = "UNPAID_AUTO_CANCEL";

    // Table Name
    public static final String TBL_APPT_CANCELLATION_REASON_MASTER = "appointment_cancellation_reason_master";

    // Primary Identifier
    public static final String COL_APPT_CANCELLATION_REASON_MASTER_ID = "appointment_cancellation_reason_master_id";

    // Foreign Keys / Business Keys
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_APPT_CANCELLATION_REASON_CODE = "appt_cancellation_reason_code";

    // Attributes
    public static final String COL_LABEL = "acrm_label";
    public static final String COL_SHOW_TO_STAFF = "acrm_show_to_staff";
    public static final String COL_SHOW_TO_PATIENT = "acrm_show_to_patient";
    public static final String COL_SHOW_IN_AVAILABILITY_MODIFICATION = "acrm_show_in_availability_modification";
    public static final String COL_AVAILABILITY_MODIFICATION_DISPLAY_ORDER = "acrm_availability_modification_display_order";
    public static final String COL_STAFF_DISPLAY_ORDER = "acrm_staff_display_order";
    public static final String COL_PATIENT_DISPLAY_ORDER = "acrm_patient_display_order";
    public static final String COL_REFUND_POLICY = "acrm_refund_policy";

    // Constraints
    public static final int REASON_CODE_MAX_LENGTH = 50;
    public static final int LABEL_MAX_LENGTH = 200;

    private ApptCancellationReasonConst() {
    }
}
