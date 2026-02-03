package sentia.aryamba.clinic_mgmt.modules.doctor_availability.constants;

public class TimeSlotmetaDataConstants {

    private TimeSlotmetaDataConstants() {
        // Prevent instantiation
    }

    /* -------------------- Table Name -------------------- */
    public static final String TABLE_NAME = "timeslots_metadata";

    /* -------------------- Column Names -------------------- */
    public static final String COL_TIMESLOTS_METADATA_ID = "timeslots_metadata_id";
    public static final String COL_LASTGENERATED_AVAILABILITY_ID = "lastgenerated_availability_id";
    public static final String COL_START_DATE = "start_date";
    public static final String COL_END_DATE = "end_date";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_LASTGENERATED_DATE = "lastgenerated_date";


    public static final String COL_CREATED_BY = "created_by";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_UPDATED_BY = "updated_by";
    public static final String COL_UPDATED_AT = "updated_at";
}
