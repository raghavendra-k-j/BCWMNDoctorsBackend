package sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants;

public final class DoctorSlotConst {

    private DoctorSlotConst() {
    }

    public static final String TBL_DOCTOR_SLOT = "doctor_slot";

    public static final String COL_SLOT_ID   = "slot_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_STARTS_AT = "starts_at";
    public static final String COL_ENDS_AT   = "ends_at";
    public static final String COL_STATUS    = "status";

    public static final int STATUS_MAX_LEN = 50;
}
