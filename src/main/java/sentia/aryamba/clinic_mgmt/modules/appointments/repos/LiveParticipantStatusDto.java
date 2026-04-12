package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

/**
 * DTO projection for live participant status.
 * Only transfers apptId - used by MeetingRealtimeStatusApi
 * to determine which appointments have live meetings.
 */
public interface LiveParticipantStatusDto {
    Long getApptId();
}
