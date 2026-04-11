package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MedicalRecordsStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for querying appointment list.
 *
 * Naming convention:
 * - `...Date...` means calendar date only.
 * - `...DateTime...` means exact timestamp.
 * - `FromInclusive` is an inclusive lower bound.
 * - `ToInclusive` is an inclusive upper bound for date-only filters.
 * - `ToExclusive` is an exclusive upper bound for datetime filters.
 *
 * Date filter contract:
 * - For one dimension, callers must send either date-only fields or datetime fields, not both.
 *
 * Examples:
 * - `apptDateFromInclusive = 2026-04-11`, `apptDateToInclusive = 2026-04-12`
 *   includes appointments on April 11 and April 12.
 * - `apptDateTimeFromInclusive = 2026-04-11T09:00`,
 *   `apptDateTimeToExclusive = 2026-04-11T18:01`
 *   includes the full 6:00 PM minute.
 * - `createdDateToInclusive = 2026-04-11`
 *   is normalized to `createdDateTimeToExclusive = 2026-04-12T00:00`.
 *
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryApptListReq extends PagedReq {

    private List<ApptDerivedStatus> derivedStatuses;
    private List<ApptDerivedPaymentStatus> derivedPaymentStatuses;

    private String query;

    // ID List Filters
    private List<String> patientIds;
    private List<Long> doctorIds;
    private List<Long> createdByIds;
    private List<Long> clinicalCategoryIds;
    private List<Long> apptTypeIds;
    private List<MedicalRecordsStatus> medicalRecordsStatuses;

    // Appointment date-only filters. Inclusive by date and mutually exclusive with
    // apptDateTimeFromInclusive/apptDateTimeToExclusive.
    private LocalDate apptDateFromInclusive;
    private LocalDate apptDateToInclusive;

    // Appointment datetime filters. `fromInclusive` is inclusive and `toExclusive` is exclusive.
    private LocalDateTime apptDateTimeFromInclusive;
    private LocalDateTime apptDateTimeToExclusive;

    // Created-at date-only filters. Inclusive by date and mutually exclusive with
    // createdDateTimeFromInclusive/createdDateTimeToExclusive.
    private LocalDate createdDateFromInclusive;
    private LocalDate createdDateToInclusive;

    // Created-at datetime filters. `fromInclusive` is inclusive and `toExclusive` is exclusive.
    private LocalDateTime createdDateTimeFromInclusive;
    private LocalDateTime createdDateTimeToExclusive;

    // Sorting
    private List<SortCriteria> sortCriteria;
}
