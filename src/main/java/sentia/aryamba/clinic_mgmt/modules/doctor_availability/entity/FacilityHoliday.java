package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = DBConstants.TblFacilityHoliday.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityHoliday  extends AuditableActivatableEntity implements AuditTrackable<FacilityHoliday>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblFacilityHoliday.HOLIDAY_ID)
    private Long holidayId;

    @Column(name = DBConstants.TblFacilityHoliday.FACILITY_ID)
    private Long facilityId;

    @Column(name = DBConstants.TblFacilityHoliday.BRANCH_ID)
    private Long branchId;

    @Column(name = DBConstants.TblFacilityHoliday.HOLIDAY_DATE)
    private LocalDate holidayDate;

    @Transient
    private LocalDate existingHolidayDate;

    @Column(name = DBConstants.TblFacilityHoliday.DESCRIPTION)
    private String description;

    @Column(name = DBConstants.TblFacilityHoliday.RECURRENCE_TYPE)
    private String recurrenceType; // NONE, ANNUAL, WEEKLY

    @Column(name = DBConstants.TblFacilityHoliday.TRANS_ID)
    private Long transId;

    @Column(name = DBConstants.TblFacilityHoliday.FROM_TIME)
    private LocalTime fromTime; // NONE, ANNUAL, WEEKLY

    @Column(name = DBConstants.TblFacilityHoliday.TO_TIME)
    private LocalTime toTime;

    @Column(name = DBConstants.TblFacilityHoliday.REASON)
    private String reason;

    @Transient
    private LocalDate fromDate;

    @Transient
    private LocalDate toDate;

    /*@Column(name = DBConstants.TblFacilityHoliday.CREATED_BY)
    private String createdBy;

    @Column(name = DBConstants.TblFacilityHoliday.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblFacilityHoliday.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblFacilityHoliday.UPDATED_DATE)
    private LocalDate updatedDate;*/

    @Override
    public List<AuditValue> getAuditData(FacilityHoliday oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.holidayId.toString();
    }

    @Override
    public String getTableName() {
        return DBConstants.TblFacilityHoliday.TABLE_NAME;
    }

    @Override
    public FacilityHoliday clone() {
        try {
            return (FacilityHoliday) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}