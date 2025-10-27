package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = DBConstants.TblDoctorTimeslots.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorTimeslot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_ID)
    private Long slotId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DBConstants.TblDoctorTimeslots.AVAILABILITY_ID)
    private DoctorAvailability doctorAvailability;

    @Column(name = DBConstants.TblDoctorTimeslots.FACILITY_ID)
    private Integer facilityId;

    @Column(name = DBConstants.TblDoctorTimeslots.BRANCH_ID)
    private Integer branchId;

    @Column(name = DBConstants.TblDoctorTimeslots.DOCTOR_ID)
    private String doctorId;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_DATE)
    private LocalDate slotDate;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_START)
    private LocalTime slotStart;

    @Column(name = DBConstants.TblDoctorTimeslots.SLOT_END)
    private LocalTime slotEnd;

    @Column(name = DBConstants.TblDoctorTimeslots.IS_BOOKED)
    private Boolean isBooked = false;

    @Column(name = DBConstants.TblDoctorTimeslots.BOOKED_BY)
    private String bookedBy;

    @Column(name = DBConstants.TblDoctorTimeslots.BOOKING_DATE)
    private LocalDate bookingDate;

    @Column(name = DBConstants.TblDoctorTimeslots.CREATED_BY, nullable = false)
    private String createdBy;

    @Column(name = DBConstants.TblDoctorTimeslots.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblDoctorTimeslots.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblDoctorTimeslots.UPDATED_DATE)
    private LocalDate updatedDate;
}