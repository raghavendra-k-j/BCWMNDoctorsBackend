package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ApptNotificationService {

    public void sendApptCreationNotification(Long apptId) {
        log.info("Sending appointment creation notification for appointment ID: {}", apptId);
    }

}
