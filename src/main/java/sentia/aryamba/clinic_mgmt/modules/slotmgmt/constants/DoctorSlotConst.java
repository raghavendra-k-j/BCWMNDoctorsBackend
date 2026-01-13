package sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants;


public final class DoctorSlotConst {

    private DoctorSlotConst() {
    }

    public static final String TABLE_NAME = "doctor_timeslots";

    public static final String COL_SLOT_ID   = "doctor_timeslots_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_STARTS_AT = "dtsl_slot_starts_at";
    public static final String COL_ENDS_AT   = "dtsl_slot_ends_at";
    public static final String COL_STATUS    = "dtsl_status";

    // Slot hold tracking
    public static final String COL_HOLD_EXPIRES_AT = "dtsl_hold_expires_at";
    public static final String COL_APPOINTMENT_ID = "appointment_id";

}
