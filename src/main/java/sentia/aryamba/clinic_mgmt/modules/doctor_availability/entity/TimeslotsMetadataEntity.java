package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.constants.TimeSlotmetaDataConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, nullable = false)
    private Integer createdBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE, nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY, nullable = false)
    private Integer updatedBy;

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

}
