package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptMeetingConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 * Table Review: COMPLETED
 * TODO: Add Indexes for frequently queried columns
 * TODO: Add foreign key constraints if applicable
 */
@Entity
@Table(name = ApptMeetingConst.TBL_APPT_MEETING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptMeetingEntity implements AuditTrackable<ApptMeetingEntity>, Cloneable {

    @Id
    @Column(name = ApptMeetingConst.COL_APPT_MEETING_ID)
    private String apptMeetingId;

    @Column(name = ApptMeetingConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptMeetingConst.COL_SESSION_FIRST_STARTED_AT)
    private LocalDateTime sessionFirstStartedAt;

    @Column(name = ApptMeetingConst.COL_STARTED_AT)
    private LocalDateTime startedAt;

    @Column(name = ApptMeetingConst.COL_ENDED_AT)
    private LocalDateTime endedAt;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;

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