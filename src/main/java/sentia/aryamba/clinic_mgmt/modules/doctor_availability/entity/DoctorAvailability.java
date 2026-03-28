package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.converter.BreakSlotConverter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.converter.DayOfWeekListConverter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


@Getter
@Setter

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = DBConstants.TblDoctorAvailability.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DoctorAvailability extends AuditableActivatableEntity implements AuditTrackable<DoctorAvailability>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorAvailability.AVAILABILITY_ID)
    private Long availabilityId;

    @Column(name = DBConstants.TblDoctorAvailability.FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = DBConstants.TblDoctorAvailability.BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = DBConstants.TblDoctorAvailability.DOCTOR_ID, nullable = false, length = 50)
    private Long doctorId;

    @Column(name = DBConstants.TblDoctorAvailability.CONSULTATION_TYPE, nullable = false)
    @Enumerated(EnumType.STRING)
    private ConsultationType consultationType;

    @Column(name = DBConstants.TblDoctorAvailability.DAY_OF_WEEK, nullable = false)
//    @ElementCollection
//    @Enumerated(EnumType.STRING)
    @Convert(converter = DayOfWeekListConverter.class)
    private List<DayOfWeek> dayOfWeek;

    @Column(name = DBConstants.TblDoctorAvailability.START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = DBConstants.TblDoctorAvailability.END_TIME, nullable = false)
    private LocalTime endTime;

    @Column(name = DBConstants.TblDoctorAvailability.SLOT_DURATION, nullable = false)
    private Integer slotDuration;

    @Convert(converter = BreakSlotConverter.class)
    @Column(name = DBConstants.TblDoctorAvailability.BREAK_SLOTS, columnDefinition = "JSON" , length = 255)
    private List<BreakSlotDTO> breakSlots;

    @Column(name = DBConstants.TblDoctorAvailability.BUFFER_TIME, length = 255)
    private Long bufferTime;

    @Column(name = DBConstants.TblDoctorAvailability.GENERATE_SLOTSON_FACHOLIDAY)
    private Boolean generateSlotsOnFacHoliday = false;

    @Column(name = DBConstants.TblDoctorAvailability.EFFECTIVE_FROM)
    private LocalDate effectiveFrom;

    @Column(name = DBConstants.TblDoctorAvailability.EFFECTIVE_TO)
    private LocalDate effectiveTo;

   /* @Column(name = DBConstants.TblDoctorAvailability.IS_ACTIVE)
    private Boolean isActive = true;*/

    /*@Column(name = DBConstants.TblDoctorAvailability.CREATED_BY, nullable = false, length = 50)
    private Long createdBy;

    @Column(name = DBConstants.TblDoctorAvailability.CREATED_DATE, nullable = false)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.TblDoctorAvailability.UPDATED_BY, length = 50)
    private Long updatedBy;

    @Column(name = DBConstants.TblDoctorAvailability.UPDATED_DATE)
    private LocalDateTime updatedDate;*/

    public enum ConsultationType { ONLINE, OFFLINE }
    public enum DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }


    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DoctorAvailability oldEntity) {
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
        return this.availabilityId.toString();
    }

    @Override
    public String getTableName() {
        return DBConstants.TblDoctorAvailability.TABLE_NAME;
    }

    @Override
    public DoctorAvailability clone() {
        try {
            return (DoctorAvailability) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

