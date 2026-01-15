package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;

/** DTO Used to transfer meeting and its participants data between the code*/
public record ApptMeetingDto(
        ApptMeetingEntity meeting,
        MeetingParticipantEntity staffParticipant,
        MeetingParticipantEntity patientParticipant
) {
}