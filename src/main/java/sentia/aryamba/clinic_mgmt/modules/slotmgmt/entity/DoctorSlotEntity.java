package sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants.DoctorSlotConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: PENDING // TODO: Review the Code
 * Table Review: PENDING // TODO: Review the Table
 */
@Entity
@Table(name = DoctorSlotConst.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorSlotEntity implements AuditTrackable<DoctorSlotEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DoctorSlotConst.COL_SLOT_ID)
    private Long slotId;

    @Column(name = DoctorSlotConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = DoctorSlotConst.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = DoctorSlotConst.COL_STARTS_AT)
    private LocalDateTime startsAt;

    @Column(name = DoctorSlotConst.COL_ENDS_AT)
    private LocalDateTime endsAt;

    @Convert(converter = SlotStatusConverter.class)
    @Column(name = DoctorSlotConst.COL_STATUS)
    private SlotStatus status;

    @Column(name = DoctorSlotConst.COL_HOLD_EXPIRES_AT)
    private LocalDateTime holdExpiresAt;

    //TODO: Rename the column name to apptId for consistency
    @Column(name = DoctorSlotConst.COL_APPOINTMENT_ID)
    private Long appointmentId;

    public void setApptId(Long apptId) {
        this.appointmentId = apptId;
    }

    public Long getApptId() {
        return this.appointmentId;
    }


    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Version
    @Column(name = EntityConst.COL_VERSION)
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = SlotStatus.AVAILABLE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DoctorSlotEntity oldEntity) {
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
        return slotId != null ? slotId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return DoctorSlotConst.TABLE_NAME;
    }

    public Integer getDurationInMinutes() {
        if (startsAt != null && endsAt != null) {
            return (int) Duration.between(startsAt, endsAt).toMinutes();
        }
        return null;
    }

    @Override
    public DoctorSlotEntity clone() {
        try {
            return (DoctorSlotEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

}
