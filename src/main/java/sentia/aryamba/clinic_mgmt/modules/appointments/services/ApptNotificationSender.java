package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfig;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptNotificationSender {

    /**
     * Sends notification when appointment is created and not yet confirmed.
     */
    @Async(ApptThreadConfig.APPT_CREATE_NOTIFICATION_EXECUTOR)
    public void sendCreatedNotification(@NotNull Long apptId) {
        // Implementation pending
    }

    /**
     * Sends notification when appointment is confirmed.
     */
    @Async(ApptThreadConfig.APPT_CONFIRM_NOTIFICATION_EXECUTOR)
    public void sendConfirmedNotification(@NotNull Long apptId) {
        // Implementation pending
    }

    /**
     * Sends notification when appointment is rescheduled.
     */
    @Async(ApptThreadConfig.APPT_RESCHEDULE_NOTIFICATION_EXECUTOR)
    public void sendRescheduledNotification(@NotNull Long apptId) {
        // Implementation pending
    }

    /**
     * Sends notification when appointment is cancelled.
     */
    @Async(ApptThreadConfig.APPT_CANCEL_NOTIFICATION_EXECUTOR)
    public void sendCancelledNotification(@NotNull Long apptId) {
        // Implementation pending
    }

    /**
     * Sends notification when appointment is completed.
     */
    @Async(ApptThreadConfig.APPT_COMPLETED_NOTIFICATION_EXECUTOR)
    public void sendCompletedNotification(@NotNull Long apptId) {
        // Implementation pending
    }
}
