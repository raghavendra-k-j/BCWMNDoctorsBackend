package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = DBConstants.TblDoctorNonWorkingDays.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorNonWorkingDay  extends AuditableActivatableEntity implements AuditTrackable<DoctorNonWorkingDay>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorNonWorkingDays.LEAVE_ID)
    private Long leaveId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.DOCTOR_ID, nullable = false)
    private Long doctorId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.BATCH_ID)
    private Long batchId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.BRANCH_ID)
    private Long branchId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.LEAVE_DATE, nullable = false)
    private LocalDate leaveDate;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.FROM_DATETIME)
    private LocalTime fromDateTime;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.TO_DATETIME)
    private LocalTime toDateTime;


    @Column(name = DBConstants.TblDoctorNonWorkingDays.DESCRIPTION)
    private String description;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.REASON)
    private String reason;

    @Transient
    private LocalDate fromDate;

    @Transient
    private LocalDate toDate;

    @Transient
    private Boolean fullDay;


   /* @Column(name = DBConstants.TblDoctorNonWorkingDays.CREATED_BY)
    private Long createdBy;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.UPDATED_BY)
    private Long updatedBy;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.UPDATED_DATE)
    private LocalDate updatedDate;*/

    @Override
    public List<AuditValue> getAuditData(DoctorNonWorkingDay oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);

    }

    @Override
    public String getAuditRecordId() {
        return this.leaveId.toString();
    }

    @Override
    public String getTableName() {
        return DBConstants.TblDoctorNonWorkingDays.TABLE_NAME;
    }

    @Override
    public DoctorNonWorkingDay clone() {
        try {
            return (DoctorNonWorkingDay) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}