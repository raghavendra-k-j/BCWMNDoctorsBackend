package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ApptCreatedEventService {

    public void handle(@NotNull Long apptId) {
        log.debug("Handling appointment created event for appointment ID: {}", apptId);
    }

}
