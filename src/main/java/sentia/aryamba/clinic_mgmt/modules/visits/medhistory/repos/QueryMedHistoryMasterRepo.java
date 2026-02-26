package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;

/**
 * Custom repository interface for querying med history master records with dynamic filters.
 * Code Review: COMPLETED
 */
public interface QueryMedHistoryMasterRepo {

    /**
     * Queries med history master records with optional filters and pagination.
     */
    PagedDbRes<MedHistoryMasterListProj> queryMedHistoryMaster(Long facilityId, QueryMedHistoryReq req);
}
