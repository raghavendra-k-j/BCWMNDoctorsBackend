package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Projection for prescription summary SQL query result.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VisitPrescriptionSummaryProj {
    private Long visitId;
    private Long visitNo;
    private LocalDate visitDate;
    private String medicationNamesJson;
}