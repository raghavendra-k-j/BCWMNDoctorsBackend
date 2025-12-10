package sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.constants.DoctorSlotConst;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DoctorSlotConst.TBL_DOCTOR_SLOT)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorSlotEntity implements AuditTrackable<DoctorSlotEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DoctorSlotConst.COL_SLOT_ID, nullable = false)
    private Long slotId;

    @Column(name = DoctorSlotConst.COL_DOCTOR_ID, nullable = false)
    private Long doctorId;

    @Column(name = DoctorSlotConst.COL_STARTS_AT, nullable = false)
    private LocalDateTime startsAt;//TODO - change to time

    @Column(name = DoctorSlotConst.COL_ENDS_AT, nullable = false)
    private LocalDateTime endsAt;//TODO - change to time

    @Convert(converter = SlotStatusConverter.class)
    @Column(name = DoctorSlotConst.COL_STATUS, nullable = false, length = DoctorSlotConst.STATUS_MAX_LEN)
    private SlotStatus status;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = EntityConst.COL_VERSION, nullable = false)
    private Integer version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = SlotStatus.AVAILABLE;
        if (version == null) version = 0;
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
        return DoctorSlotConst.TBL_DOCTOR_SLOT;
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
