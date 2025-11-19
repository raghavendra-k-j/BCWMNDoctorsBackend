package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class DoctorFeeConst {

    private DoctorFeeConst() {
    }

    // Table Name
    public static final String TBL_DOCTOR_FEE = "doctor_fee";

    // Column Names
    public static final String COL_FEE_ID = "fee_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_FEE_TYPE = "fee_type";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_DISPLAY_ORDER = "display_order";
    public static final String COL_IS_CUSTOM = "is_custom";
    public static final String COL_MIN_AMOUNT = "min_amount";
    public static final String COL_MAX_AMOUNT = "max_amount";
    public static final String COL_IS_DEFAULT = "is_default";

    // Lengths / constraints
    public static final int FEE_TYPE_MAX_LEN = 50;
}