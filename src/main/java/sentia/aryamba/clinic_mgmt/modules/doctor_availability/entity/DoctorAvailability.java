package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = DBConstants.TblDoctorAvailability.TABLE_NAME)
@Getter
@Setter
public class DoctorAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorAvailability.AVAILABILITY_ID)
    private Integer availabilityId;

    @Column(name = DBConstants.TblDoctorAvailability.FACILITY_ID, nullable = false)
    private Integer facilityId;

    @Column(name = DBConstants.TblDoctorAvailability.BRANCH_ID, nullable = false)
    private Integer branchId;

    @Column(name = DBConstants.TblDoctorAvailability.DOCTOR_ID, nullable = false, length = 50)
    private String doctorId;

    @Column(name = DBConstants.TblDoctorAvailability.CONSULTATION_TYPE, nullable = false)
    @Enumerated(EnumType.STRING)
    private ConsultationType consultationType;

    @Column(name = DBConstants.TblDoctorAvailability.DAY_OF_WEEK, nullable = false)
    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;

    @Column(name = DBConstants.TblDoctorAvailability.START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = DBConstants.TblDoctorAvailability.END_TIME, nullable = false)
    private LocalTime endTime;

    @Column(name = DBConstants.TblDoctorAvailability.SLOT_DURATION, nullable = false)
    private Integer slotDuration;

    @Column(name = DBConstants.TblDoctorAvailability.BREAK_SLOTS, length = 255)
    private String breakSlots;

    @Column(name = DBConstants.TblDoctorAvailability.IS_RECURRING)
    private Boolean isRecurring = true;

    @Column(name = DBConstants.TblDoctorAvailability.EFFECTIVE_FROM)
    private LocalDate effectiveFrom;

    @Column(name = DBConstants.TblDoctorAvailability.EFFECTIVE_TO)
    private LocalDate effectiveTo;

    @Column(name = DBConstants.TblDoctorAvailability.IS_ACTIVE)
    private Boolean isActive = true;

    @Column(name = DBConstants.TblDoctorAvailability.CREATED_BY, nullable = false, length = 50)
    private String createdBy;

    @Column(name = DBConstants.TblDoctorAvailability.CREATED_DATE, nullable = false)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.TblDoctorAvailability.UPDATED_BY, length = 50)
    private String updatedBy;

    @Column(name = DBConstants.TblDoctorAvailability.UPDATED_DATE)
    private LocalDateTime updatedDate;

    public enum ConsultationType { ONLINE, OFFLINE }
    public enum DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }
}

