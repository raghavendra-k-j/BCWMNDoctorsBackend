package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummaryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitCategoryMedHistorySummaryProj;

import java.util.List;

/**
 * Custom repository for querying med history summary by visit category.
 * Code Review: COMPLETED
 */
public interface VisitCategoryMedHistorySummaryRepo {
    List<VisitCategoryMedHistorySummaryProj> queryVisitCategoryMedHistorySummary(VisitCategoryMedHistorySummaryReq req);
}