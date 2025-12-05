package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptMeetingConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = ApptMeetingConst.TBL_APPT_MEETING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApptMeetingEntity implements AuditTrackable<ApptMeetingEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptMeetingConst.COL_APPT_MEETING_ID)
    private Long apptMeetingId;

    @Column(name = ApptMeetingConst.COL_APPT_ID, nullable = false)
    private Long apptId;

    @Column(name = ApptMeetingConst.COL_DOCTOR_LINK, length = ApptMeetingConst.LINK_MAX_LEN)
    private String doctorLink;

    @Column(name = ApptMeetingConst.COL_CO_HOST_LINK, length = ApptMeetingConst.LINK_MAX_LEN)
    private String coHostLink;

    @Column(name = ApptMeetingConst.COL_PATIENT_LINK, length = ApptMeetingConst.LINK_MAX_LEN)
    private String patientLink;

    @Column(name = ApptMeetingConst.COL_CO_PARTICIPANT_LINK, length = ApptMeetingConst.LINK_MAX_LEN)
    private String coParticipantLink;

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

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptMeetingEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    @JsonIgnore
    public String getAuditRecordId() {
        return String.valueOf(apptMeetingId);
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptMeetingConst.TBL_APPT_MEETING;
    }

    @Override
    public ApptMeetingEntity clone() {
        try {
            return (ApptMeetingEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
