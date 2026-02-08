package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class MeetingParticipantConst {

    // Table Name
    public static final String TBL_APPT_MEETING_PARTICIPANT = "appointment_meeting_participant";

    // Column Names
    public static final String COL_MEETING_PARTICIPANT_ID = "meeting_participant_id";
    public static final String COL_APPT_MEETING_ID = "appointment_meeting_id";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_TYPE = "user_type";
    public static final String COL_GUEST_NAME = "ampt_guest_name";

    public static final String COL_PASSWORD = "ampt_password";
    public static final String COL_SESSION_TOKEN = "ampt_session_token";
    public static final String COL_JOINED_AT = "ampt_joined_at";
    public static final String COL_LEFT_AT = "ampt_left_at";
    public static final String COL_LAST_ACTIVE_AT = "ampt_last_active_at";
    public static final String COL_IS_LIVE = "ampt_is_live";
    public static final String COL_PRESENCE_LOCATION = "ampt_presence_location";

    // Lengths
    public static final int MAX_LEN_GUEST_NAME = 100;
}
