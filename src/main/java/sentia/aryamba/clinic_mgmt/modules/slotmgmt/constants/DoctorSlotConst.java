package sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants;

public final class DoctorSlotConst {

    private DoctorSlotConst() {
    }

    public static final String TBL_DOCTOR_SLOT = "doctor_timeslots";

    public static final String COL_SLOT_ID   = "doctor_timeslots_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_SLOT_DATE = "dtsl_slot_date";
    public static final String COL_STARTS_AT = "dtsl_slot_starts_at";
    public static final String COL_ENDS_AT   = "dtsl_slot_ends_at";
    public static final String COL_STATUS    = "dtsl_status";//TODO - to be removed

//    Arpitha - new columns
    public static final String COL_DTSL_ID  = "dtsl_dvl_id";
    public static final String COL_DTSL_BOOKED = "dtsl_is_booked";
    public static final String COL_DTSL_BOOKED_BY = "dtsl_booked_by";
    public static final String COL_DTSL_BOOKING_DATE   = "dtsl_booking_date";

    public static final int STATUS_MAX_LEN = 50;
}
