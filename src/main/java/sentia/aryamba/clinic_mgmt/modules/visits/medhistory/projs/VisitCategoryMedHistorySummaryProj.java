package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Native SQL projection for visit-level medical history summary.
 * The medHistoryNamesJson field holds the raw JSON_ARRAYAGG output from MySQL.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VisitCategoryMedHistorySummaryProj {
    private Long visitHeaderId;
    private Long visitNo;
    private LocalDate visitDate;
    private String medHistoryNamesJson;
    private Long risksCount;
}
