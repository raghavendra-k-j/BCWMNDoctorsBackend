package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.MeetingParticipantConst;

import java.time.LocalDateTime;

@Entity
@Table(name = MeetingParticipantConst.TBL_MEETING_PARTICIPANT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingParticipantEntity {

    @Id
    @Column(name = MeetingParticipantConst.COL_MEETING_PARTICIPANT_ID)
    private String meetingParticipantId;

    @Column(name = MeetingParticipantConst.COL_MEETING_ID)
    private Long meetingId;

    @Column(name = MeetingParticipantConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = MeetingParticipantConst.COL_PATIENT_ID)
    private Long patientId;

    @Column(name = MeetingParticipantConst.COL_SESSION_TOKEN)
    private String sessionToken;

    @Column(name = MeetingParticipantConst.COL_JOINED_AT)
    private LocalDateTime joinedAt;

    @Column(name = MeetingParticipantConst.COL_LEFT_AT)
    private LocalDateTime leftAt;

    @Column(name = MeetingParticipantConst.COL_LAST_ACTIVE_AT)
    private LocalDateTime lastActiveAt;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Check if this participant is a guest (both staffId and patientId are null).
     */
    public boolean isGuest() {
        return staffId == null && patientId == null;
    }
}

