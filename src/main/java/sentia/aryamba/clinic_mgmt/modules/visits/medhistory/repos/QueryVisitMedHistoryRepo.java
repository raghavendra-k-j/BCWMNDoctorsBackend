package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistorySummaryListReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitMedHistorySummaryProj;

import java.util.List;

/**
 * Custom repository for querying visit-level medical history summaries.
 * Code Review: COMPLETED
 */
public interface QueryVisitMedHistoryRepo {
    List<VisitMedHistorySummaryProj> queryVisitMedHistorySummary(PatientMedHistorySummaryListReq req);
}