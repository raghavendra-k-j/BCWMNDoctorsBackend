package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.MedicalHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = DBConstants.TblDoctorTimeslots.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorTimeslot  extends AuditableActivatableEntity implements AuditTrackable<DoctorTimeslot>, Cloneable {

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

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

   /*

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;



    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;*/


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

   /* @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }*/

    @Override
    public DoctorTimeslot clone() {
        try {
            return (DoctorTimeslot) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

  /*  @Column(name = DBConstants.TblDoctorTimeslots.CREATED_BY, nullable = false)
    private String createdBy;

    @Column(name = DBConstants.TblDoctorTimeslots.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblDoctorTimeslots.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblDoctorTimeslots.UPDATED_DATE)
    private LocalDate updatedDate;*/
}