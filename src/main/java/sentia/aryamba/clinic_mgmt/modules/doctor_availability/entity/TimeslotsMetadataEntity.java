package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.constants.TimeSlotmetaDataConstants;

import java.time.LocalDate;

@Entity
@Table(
        name = TimeSlotmetaDataConstants.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeslotsMetadataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = TimeSlotmetaDataConstants.COL_TIMESLOTS_METADATA_ID)
    private Long timeslotsMetadataId;


    @Column(name = TimeSlotmetaDataConstants.COL_LASTGENERATED_AVAILABILITY_ID, nullable = false)
    private Long lastGeneratedAvailabilityId;

    @Column(name = TimeSlotmetaDataConstants.COL_DOCTOR_ID, nullable = false)
    private Long doctorId;

    @Column(name = TimeSlotmetaDataConstants.COL_START_DATE, nullable = false)
    private LocalDate startDate;

    @Column(name = TimeSlotmetaDataConstants.COL_END_DATE, nullable = false)
    private LocalDate endDate;

    @Column(name = TimeSlotmetaDataConstants.COL_LASTGENERATED_DATE, nullable = false)
    private LocalDate lastGeneratedDate;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE, nullable = false)
    private LocalDate createdAt;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, nullable = false)
    private Integer createdBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE, nullable = false)
    private LocalDate updatedAt;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY, nullable = false)
    private Integer updatedBy;
}
