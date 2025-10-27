package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import java.time.LocalDate;

@Entity
@Table(name = DBConstants.TblDoctorNonWorkingDays.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorNonWorkingDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblDoctorNonWorkingDays.LEAVE_ID)
    private Long leaveId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.DOCTOR_ID, nullable = false)
    private String doctorId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.FACILITY_ID)
    private Integer facilityId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.BRANCH_ID)
    private Integer branchId;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.LEAVE_DATE, nullable = false)
    private LocalDate leaveDate;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.DESCRIPTION)
    private String description;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.CREATED_BY)
    private String createdBy;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblDoctorNonWorkingDays.UPDATED_DATE)
    private LocalDate updatedDate;
}