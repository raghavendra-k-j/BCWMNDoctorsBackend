package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class DoctorFeeConst {

    private DoctorFeeConst() {
    }

    // Table Name
    public static final String TBL_DOCTOR_FEE = "doctor_consultation_fee";

    // Column Names
    public static final String COL_FEE_ID = "doctor_consultation_fee_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_FEE_TYPE = "fee_type";
    public static final String COL_AMOUNT = "dcnf_fee_amount";
//    TODO - bindu
    public static final String COL_DISPLAY_ORDER = "display_order";
    public static final String COL_IS_CUSTOM = "is_custom";
    public static final String COL_MIN_AMOUNT = "min_amount";
    public static final String COL_MAX_AMOUNT = "max_amount";
    public static final String COL_IS_DEFAULT = "is_default";//TODO - to be removed

    //25Nov2025 Arpitha
    public static final String COL_BRANCH_ID = "branch_id";
//    public static final String COL_APPOINTMENT_TYPE_MASTER_ID = "appointment_type_master_id";
    public static final String COL_DCNF_EFFECTIVE_FROM = "dcnf_effective_from";
    public static final String COL_DCNF_CURRENCY = "dcnf_currency";
    public static final String COL_DCNF_EFFECTIVE_DATE = "dcnf_effective_date";
    public static final String COL_DCNF_REMARKS = "dcnf_remarks";





    // Lengths / constraints
    public static final int FEE_TYPE_MAX_LEN = 50;
}