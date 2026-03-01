package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DBConstants.TblDoctorTimeslots.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DoctorTimeslot implements AuditTrackable<DoctorTimeslot>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_ID)
    private Long slotId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DBConstants.TblDoctorTimeslots.AVAILABILITY_ID)
    private DoctorAvailability doctorAvailability;

    @Column(name = DBConstants.TblDoctorTimeslots.FACILITY_ID)
    private Long facilityId;

    @Column(name = DBConstants.TblDoctorTimeslots.BRANCH_ID)
    private Long branchId;

    @Column(name = DBConstants.TblDoctorTimeslots.DOCTOR_ID)
    private Long doctorId;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_DATE)
    private LocalDate slotDate;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_START)
    private LocalDateTime slotStart;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_END)
    private LocalDateTime slotEnd;

    @Column(name = DBConstants.TblDoctorTimeslots.IS_BOOKED)
    private Boolean isBooked = false;

    @Column(name = DBConstants.TblDoctorTimeslots.BOOKED_BY)
    private String bookedBy;

    @Column(name = DBConstants.TblDoctorTimeslots.STATUS)
    private String status;

    @Column(name = DBConstants.TblDoctorTimeslots.BOOKING_DATE)
    private LocalDate bookingDate;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    private UserType  updatedByUserType;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (isActive == null) isActive = Boolean.TRUE;

    }


    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;

        updatedAt = LocalDateTime.now();
    }


    @Override
    public List<AuditValue> getAuditData(DoctorTimeslot oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.slotId.toString();
    }

    @Override
    public String getTableName() {
        return DBConstants.TblDoctorTimeslots.TABLE_NAME;
    }

    @Override
    public DoctorTimeslot clone() {
        try {
            return (DoctorTimeslot) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}