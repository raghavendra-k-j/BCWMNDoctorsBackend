package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MedicalRecordsStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Canonical repo-facing appointment list query.
 *
 * Rules:
 * - All datetime bounds use `fromInclusive` / `toExclusive`.
 * - Created-at filters are always normalized to datetime before reaching the repository.
 * - Appointment datetime filters use overlap semantics.
 */
public record ApptListQueryCriteria(
        List<ApptDerivedStatus> derivedStatuses,
        List<ApptDerivedPaymentStatus> derivedPaymentStatuses,
        String query,
        List<String> patientIds,
        List<Long> doctorIds,
        List<Long> createdByIds,
        List<Long> clinicalCategoryIds,
        List<Long> apptTypeIds,
        List<MedicalRecordsStatus> medicalRecordsStatuses,
        LocalDate apptDateFromInclusive,
        LocalDate apptDateToInclusive,
        LocalDateTime apptDateTimeFromInclusive,
        LocalDateTime apptDateTimeToExclusive,
        LocalDateTime createdDateTimeFromInclusive,
        LocalDateTime createdDateTimeToExclusive,
        List<SortCriteria> sortCriteria,
        int pageNumber,
        int pageSize
) {}
