package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptMeetingConst {
    // Table Name
    public static final String TBL_APPT_MEETING = "appointment_meeting";

    // Column Names
    public static final String COL_APPT_MEETING_ID = "appointment_meeting_id";
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_DOCTOR_LINK = "doctor_link";
    public static final String COL_CO_HOST_LINK = "co_host_link";
    public static final String COL_PATIENT_LINK = "patient_link";
    public static final String COL_CO_PARTICIPANT_LINK = "co_participant_link";

    // Length Constants
    public static final int LINK_MAX_LEN = 255;
}
