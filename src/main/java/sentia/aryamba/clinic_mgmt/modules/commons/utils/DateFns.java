package sentia.aryamba.clinic_mgmt.modules.commons.utils;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class DateFns {

    /**
     * Calculate years between two dates
     */
    public static Integer years(LocalDate from, LocalDate to) {
        if (from == null || to == null) return null;
        if (from.isAfter(to)) return 0;
        return Period.between(from, to).getYears();
    }

    public static Integer years(LocalDate from) {
        return years(from, LocalDate.now());
    }


    public static List<LocalDate> getDatesBetween(LocalDate start, LocalDate end) {
        return start.datesUntil(end.plusDays(1))
                .toList();
    }

}
