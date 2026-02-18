package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.MeetingParticipantConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.AttendeeRole;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocation;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.PresenceLocationConverter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 * Table Review: COMPLETED
 * TODO: Add Indexes for frequently queried columns
 * TODO: Add foreign key constraints if applicable
 */
@Entity
@Table(name = MeetingParticipantConst.TBL_APPT_MEETING_PARTICIPANT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeetingParticipantEntity implements AuditTrackable<MeetingParticipantEntity>, Cloneable {

    @Id
    @Column(name = MeetingParticipantConst.COL_MEETING_PARTICIPANT_ID)
    private Long meetingParticipantId;

    @Column(name = MeetingParticipantConst.COL_APPT_MEETING_ID)
    private String apptMeetingId;

    @Column(name = MeetingParticipantConst.COL_USER_TYPE)
    private UserType userType;

    @Column(name = MeetingParticipantConst.COL_USER_ID)
    private String userId;

    @Column(name = MeetingParticipantConst.COL_GUEST_NAME)
    private String guestName;

    @Column(name = MeetingParticipantConst.COL_PASSWORD)
    private String password;

    @Column(name = MeetingParticipantConst.COL_SESSION_TOKEN)
    private String sessionToken;

    @Column(name = MeetingParticipantConst.COL_JOINED_AT)
    private LocalDateTime joinedAt;

    @Column(name = MeetingParticipantConst.COL_LEFT_AT)
    private LocalDateTime leftAt;

    @Column(name = MeetingParticipantConst.COL_LAST_ACTIVE_AT)
    private LocalDateTime lastActiveAt;

    @Column(name = MeetingParticipantConst.COL_IS_LIVE)
    private Boolean isLive;

    @Column(name = MeetingParticipantConst.COL_PRESENCE_LOCATION)
    @Convert(converter = PresenceLocationConverter.class)
    private PresenceLocation presenceLocation;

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
        return userId == null;
    }

    @Override
    public List<AuditValue> getAuditData(MeetingParticipantEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return meetingParticipantId != null ? meetingParticipantId.toString() : null;
    }

    @Override
    public String getTableName() {
        return MeetingParticipantConst.TBL_APPT_MEETING_PARTICIPANT;
    }

    @Override
    public MeetingParticipantEntity clone() {
        try {
            return (MeetingParticipantEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    public AttendeeRole getAttendeeRole() {
        if (this.getUserType() == null) {
            return AttendeeRole.GUEST;
        } else if (this.getUserType().isStaff()) {
            return AttendeeRole.DOCTOR;
        } else if (this.getUserType().isPatient()) {
            return AttendeeRole.PATIENT;
        }
        return null;
    }

}

