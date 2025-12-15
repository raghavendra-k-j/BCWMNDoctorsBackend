package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Handles post-commit tasks for rescheduled appointments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptRescheduledEventService {

    private final ApptNotificationService notificationService;

    /**
     * Handles rescheduled appointment event.
     * Old schedule info is fetched from reschedule history.
     *
     * @param apptId The rescheduled appointment ID
     */
    public void handle(@NotNull Long apptId) {
        log.debug("Handling appointment rescheduled event for appointment ID: {}", apptId);
        notificationService.sendRescheduledNotification(apptId);
    }
}
