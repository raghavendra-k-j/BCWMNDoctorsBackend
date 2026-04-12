package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Data model for holding realtime meeting live status
 * Used by appointment list pages to display live indication in realtime.
 */
public record MeetingRealtimeStatus(
        Long apptId,
        boolean isLive
) {
}