package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ApptCodeService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public String generateApptCode() {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        return "APPT-" + timestamp;
    }
}
