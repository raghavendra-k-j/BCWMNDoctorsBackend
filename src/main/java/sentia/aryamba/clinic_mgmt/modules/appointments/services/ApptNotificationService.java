package sentia.aryamba.clinic_mgmt.modules.appointments.services;


import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Validated
public class ApptNotificationService {

    public void sendApptCreationNotification(@NotNull Long apptId) {
        log.debug("Appointment created successfully: {}", apptId);
    }

    public void sendApptCancellationNotification(@NotNull Long apptId) {
        log.debug("Appointment cancelled successfully: {}", apptId);
    }

    public void sendApptRescheduleNotification(@NotNull Long apptId) {
        log.debug("Appointment rescheduled successfully: {}", apptId);
    }
}
