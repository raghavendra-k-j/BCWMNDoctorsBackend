package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitPrescriptionSummaryProj;

import java.util.List;

/**
 * Custom repository for querying prescription summary.
 * Code Review: COMPLETED
 */
public interface VisitPrescriptionSummaryRepo {
    List<VisitPrescriptionSummaryProj> queryPrescriptionSummary(String patientId, Long excludeVisitId);
}