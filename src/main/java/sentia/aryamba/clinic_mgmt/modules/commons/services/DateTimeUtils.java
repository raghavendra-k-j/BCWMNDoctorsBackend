package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Application level date and time formatting service
 */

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


    /**
     * Formats duration in seconds to human-readable format.
     * Uses simple format: "X seconds", "X minute(s)", or "X hour(s)".
     *
     * @param seconds duration in seconds
     * @return human-readable duration string
     */
    public String formatWaitTime(long seconds) {
        if (seconds < 60) {
            return seconds + (seconds == 1 ? " second" : " seconds");
        } else if (seconds < 3600) {
            long minutes = seconds / 60;
            return minutes + (minutes == 1 ? " minute" : " minutes");
        } else {
            long hours = seconds / 3600;
            return hours + (hours == 1 ? " hour" : " hours");
        }
    }


    public String formatMinutesHumanReadable(int totalMinutes) {
        if (totalMinutes <= 0) {
            return "0 minutes";
        }
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        StringBuilder sb = new StringBuilder();
        // 1. Handle Hours
        if (hours > 0) {
            sb.append(hours);
            sb.append(hours == 1 ? " hour" : " hours");
        }
        // 2. Handle Separator
        if (hours > 0 && minutes > 0) {
            sb.append(" and ");
        }
        // 3. Handle Minutes
        if (minutes > 0) {
            sb.append(minutes);
            sb.append(minutes == 1 ? " minute" : " minutes");
        }
        return sb.toString();
    }

    /* Formats dd MMM yyyy 'at' hh:mm a - 15 Feb 2026 at 09:45 AM*/
    public String formatDateTime_ddMMMYYYY_hhmmAMPM(@NotNull LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("dd MMM yyyy 'at' hh:mm a"));
    }

    /**
     * Formats the LocalDate for display.
     * Example: 2024-06-15 -> "15 Jun 2024"
     */
    public String fmtDate_ddMMMyyyy(@NotNull LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
    }
}

