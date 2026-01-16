package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptMeetingConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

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

    @Column(name = ApptMeetingConst.COL_MEETING_UID)
    private String meetingUid;

    @Column(name = ApptMeetingConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptMeetingConst.COL_STARTED_AT)
    private LocalDateTime startedAt;

    @Column(name = ApptMeetingConst.COL_ENDED_AT)
    private LocalDateTime endedAt;


    //#region Audit Fields
    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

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
    //#endregion
}