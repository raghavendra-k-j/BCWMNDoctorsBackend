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
 * DTO for querying appointment list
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

    // Date Filters
    private LocalDate apptDateFrom;
    private LocalDate apptDateTo;
    private LocalDateTime apptDateTimeFrom;
    private LocalDateTime apptDateTimeTo;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;

    // Sorting
    private List<SortCriteria> sortCriteria;
}