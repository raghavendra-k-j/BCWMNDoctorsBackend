package sentia.aryamba.clinic_mgmt.modules.commons.utils;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Utility class for date-related functions.
 * Code Review: COMPLETED
 */
public class DateFns {

    /**
     * Calculate years between two dates
     * Example: from=2020-01-01, to=2024-01-01 -> 4 years
     * Code Review: COMPLETED
     */
    public static Integer years(LocalDate from, LocalDate to) {
        if (from == null || to == null) return null;
        if (from.isAfter(to)) return 0;
        return Period.between(from, to).getYears();
    }

    /**
     * Calculate years from a date to now
     * Example: from=2020-01-01, now=2024-01-01 -> 4 years
     * Code Review: COMPLETED
     */
    public static Integer years(LocalDate from) {
        return years(from, LocalDate.now());
    }


    /**
     * Get list of dates between two dates (inclusive)
     * Example: start=2024-01-01, end=2024-01-03 -> [2024-01-01, 2024-01-02, 2024-01-03]
     * Code Review: COMPLETED
     */
    public static List<LocalDate> getDatesBetween(LocalDate start, LocalDate end) {
        return start.datesUntil(end.plusDays(1)).toList();
    }
}
