package sentia.aryamba.clinic_mgmt.modules.appointments.services;


import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Slf4j
@Validated
public class ApptNotificationService {

    public void sendApptCreationNotification(@NotNull Long apptId) {
        log.info("Appointment created successfully: {}", apptId);
    }

    public void sendApptCancellationNotification(@NotNull Long apptId) {
        log.info("Appointment cancelled successfully: {}", apptId);
    }
}
