package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryMedicalHistorySpecs;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.specs.QueryMedHistoryMasterSpecs;

public interface QueryMedHistoryMasterRepo {
    PagedRes<MedHistoryMasterListProj> queryMedHistoryMaster(QueryMedHistoryMasterSpecs specs);
}
