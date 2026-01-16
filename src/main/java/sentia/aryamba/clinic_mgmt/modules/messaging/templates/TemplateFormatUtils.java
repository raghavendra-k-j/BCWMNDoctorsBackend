package sentia.aryamba.clinic_mgmt.modules.messaging.templates;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class TemplateFormatUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    public String stringSafe(String value) {
        return value != null ? value : "";
    }

    public String dateFormatSafe(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    public String timeFormatSafe(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : "";
    }
}
