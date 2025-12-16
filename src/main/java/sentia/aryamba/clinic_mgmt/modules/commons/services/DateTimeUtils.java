package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class DateTimeUtils {

    /**
     * Formats the LocalDateTime for display.
     * Example: 2024-06-15T14:30 -> "Jun, 15 2024 02:30 PM"
     */
    public String fmtDateTime(@NotNull LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM, dd yyyy hh:mm a"));
    }

    /**
     * Formats the LocalDateTime to date only for display.
     * Example: 2024-06-15T14:30 -> "Jun, 15 2024"
     */
    public String fmtDate(@NotNull LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM, dd yyyy"));
    }

    /**
     * Formats the LocalDate for display.
     * Example: 2024-06-15 -> "Jun, 15 2024"
     */
    public String fmtDate(@NotNull LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("MMM, dd yyyy"));
    }

    /**
     * Formats the LocalDateTime to time only for display.
     * Example: 2024-06-15T14:30 -> "02:30 PM"
     */
    public String fmtTime(@NotNull LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"));
    }

    /**
     * Formats the date time range in human-readable format.
     * Example:
     * 1. start=2024-06-15T14:30, end=2024-06-15T15:30 -> "Jun, 15 2024 02:30 PM - 03:30 PM"
     * 2. start=2024-06-15T14:30, end=2024-06-16T15:30 -> "Jun, 15 2024 02:30 PM - Jun, 16 2024 03:30 PM"
     */
    public String fmtDateTimeRange(@NotNull LocalDateTime start, @NotNull LocalDateTime end) {
        if (start.toLocalDate().equals(end.toLocalDate())) {
            return fmtDate(start) + " " + fmtTime(start) + " - " + fmtTime(end);
        }
        return fmtDateTime(start) + " - " + fmtDateTime(end);
    }


}
