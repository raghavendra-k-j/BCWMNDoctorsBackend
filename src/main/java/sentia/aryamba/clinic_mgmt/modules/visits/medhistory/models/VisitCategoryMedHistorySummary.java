package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;


/**
 * Data model for visit-level medical history summary.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VisitCategoryMedHistorySummary {
    private Long visitHeaderId;
    private Long visitNo;
    private LocalDate visitDate;
    private List<String> medHistoryNames;
    private Long risksCount;
}
