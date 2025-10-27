package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import java.time.LocalDate;

@Entity
@Table(name = DBConstants.TblFacilityHoliday.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityHoliday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblFacilityHoliday.HOLIDAY_ID)
    private Long holidayId;

    @Column(name = DBConstants.TblFacilityHoliday.FACILITY_ID)
    private Integer facilityId;

    @Column(name = DBConstants.TblFacilityHoliday.BRANCH_ID)
    private Integer branchId;

    @Column(name = DBConstants.TblFacilityHoliday.HOLIDAY_DATE)
    private LocalDate holidayDate;

    @Column(name = DBConstants.TblFacilityHoliday.DESCRIPTION)
    private String description;

    @Column(name = DBConstants.TblFacilityHoliday.RECURRENCE_TYPE)
    private String recurrenceType; // NONE, ANNUAL, WEEKLY

    @Column(name = DBConstants.TblFacilityHoliday.CREATED_BY)
    private String createdBy;

    @Column(name = DBConstants.TblFacilityHoliday.CREATED_DATE)
    private LocalDate createdDate;

    @Column(name = DBConstants.TblFacilityHoliday.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblFacilityHoliday.UPDATED_DATE)
    private LocalDate updatedDate;
}