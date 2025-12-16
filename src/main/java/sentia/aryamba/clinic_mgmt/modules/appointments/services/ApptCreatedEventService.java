package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Handles post-commit tasks for newly created appointments.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptCreatedEventService {

    private final ApptNotificationService notificationService;

    public void handle(@NotNull Long apptId) {
        log.debug("Handling appointment created event for appointment ID: {}", apptId);
        notificationService.sendCreatedNotification(apptId);
    }
}
