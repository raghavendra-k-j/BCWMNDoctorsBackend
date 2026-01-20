package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

import java.util.List;

/**
 * DTO Used to transfer meeting and its participants data
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptMeetingDto {
    private ApptMeetingEntity meetingEntity;
    private MeetingParticipantEntity staffParticipant;
    private MeetingParticipantEntity patientParticipant;
    private List<MeetingParticipantEntity> guestParticipants;
}