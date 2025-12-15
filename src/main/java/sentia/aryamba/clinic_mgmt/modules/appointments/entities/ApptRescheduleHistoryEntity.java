package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRescheduleHistoryConst;

import java.time.LocalDateTime;

@Entity
@Table(name = ApptRescheduleHistoryConst.TBL_RESCHEDULE_HISTORY)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptRescheduleHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptRescheduleHistoryConst.COL_RESCHEDULE_HISTORY_ID)
    private Long rescheduleHistoryId;

    @Column(name = ApptRescheduleHistoryConst.COL_APPT_ID, nullable = false)
    private Long apptId;

    @Column(name = ApptRescheduleHistoryConst.COL_PREV_SLOT_ID)
    private Long prevSlotId;

    @Column(name = ApptRescheduleHistoryConst.COL_PREV_STARTS_AT)
    private LocalDateTime prevStartsAt;

    @Column(name = ApptRescheduleHistoryConst.COL_PREV_ENDS_AT)
    private LocalDateTime prevEndsAt;

    @Column(name = ApptRescheduleHistoryConst.COL_PREV_DOCTOR_ID)
    private Long prevDoctorId;

    @Column(name = ApptRescheduleHistoryConst.COL_NEW_SLOT_ID)
    private Long newSlotId;

    @Column(name = ApptRescheduleHistoryConst.COL_NEW_STARTS_AT)
    private LocalDateTime newStartsAt;

    @Column(name = ApptRescheduleHistoryConst.COL_NEW_ENDS_AT)
    private LocalDateTime newEndsAt;

    @Column(name = ApptRescheduleHistoryConst.COL_NEW_DOCTOR_ID)
    private Long newDoctorId;

    @Column(name = ApptRescheduleHistoryConst.COL_RESCHEDULE_REASON)
    private String rescheduleReason;

    @Column(name = ApptRescheduleHistoryConst.COL_RESCHEDULED_BY)
    private Long rescheduledBy;

    @Column(name = ApptRescheduleHistoryConst.COL_RESCHEDULED_AT)
    private LocalDateTime rescheduledAt;

    @PrePersist
    protected void onCreate() {
        if (rescheduledAt == null) {
            rescheduledAt = LocalDateTime.now();
        }
    }
}