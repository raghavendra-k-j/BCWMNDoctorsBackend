package sentia.aryamba.clinic_mgmt.modules.appointments.config;

/**
 * Constants related to meeting
 * Code Review: COMPLETED
 */
public class MeetingConstants {


    /**
     * Threshold in seconds to consider a participant is present in meeting page.
     * This is used to avoid unclosed meetings being considered active/online because of value not being updated.
     * Value: 30 seconds
     * */
    public static final long PRESENCE_THRESHOLD_SECONDS = 30;


    /**
     * Threshold in seconds to consider a meeting is active.
     * This is used to avoid unclosed meetings being considered active/online because of value not being updated.
     * Value: 30 seconds
     * */
    public static final long ACTIVE_MEETING_FETCH_PRESENCE_THRESHOLD_SECONDS = 30;


    /**
     * Threshold in seconds to consider a meeting is unclosed and should be fetched for showing notification to users.
     * This is used to avoid unclosed meetings shown always in unclosed meeting list
     * Value: 15 minutes
     * */
    public static final long UNCLOSED_MEETING_FETCH_THRESHOLD_SECONDS = 15 * 60;
}
