package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRescheduleConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Entity
@Table(name = ApptRescheduleConst.TBL_APPT_RESCHEDULE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptRescheduleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptRescheduleConst.COL_APPT_RESCHEDULE_ID)
    private Long apptRescheduleId;

    @Column(name = ApptRescheduleConst.COL_APPT_ID, nullable = false)
    private Long apptId;

    @Column(name = ApptRescheduleConst.COL_PREV_SLOT_ID)
    private Long prevSlotId;

    @Column(name = ApptRescheduleConst.COL_PREV_STARTS_AT)
    private LocalDateTime prevStartsAt;

    @Column(name = ApptRescheduleConst.COL_PREV_ENDS_AT)
    private LocalDateTime prevEndsAt;

    @Column(name = ApptRescheduleConst.COL_PREV_DOCTOR_ID)
    private Long prevDoctorId;

    @Column(name = ApptRescheduleConst.COL_NEW_SLOT_ID)
    private Long newSlotId;

    @Column(name = ApptRescheduleConst.COL_NEW_STARTS_AT)
    private LocalDateTime newStartsAt;

    @Column(name = ApptRescheduleConst.COL_NEW_ENDS_AT)
    private LocalDateTime newEndsAt;

    @Column(name = ApptRescheduleConst.COL_NEW_DOCTOR_ID)
    private Long newDoctorId;

    @Column(name = ApptRescheduleConst.COL_RESCHEDULE_REASON)
    private String rescheduleReason;

    @Column(name = ApptRescheduleConst.COL_RESCHEDULED_BY)
    private Long rescheduledBy;

    @Enumerated(EnumType.STRING)
    @Column(name = ApptRescheduleConst.COL_RESCHEDULED_BY_USER_TYPE)
    private UserType rescheduledByUserType;

    @Column(name = ApptRescheduleConst.COL_RESCHEDULED_AT)
    private LocalDateTime rescheduledAt;

    @PrePersist
    protected void onCreate() {
        if (rescheduledAt == null) {
            rescheduledAt = LocalDateTime.now();
        }
    }
}