package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * Data model for visit-level medical history summary.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedHistorySummaryList {
    private Long visitId;
    private Long visitNo;
    private LocalDate visitDate;
    private List<String> medHistoryNames;
    private Long risksCount;
}
