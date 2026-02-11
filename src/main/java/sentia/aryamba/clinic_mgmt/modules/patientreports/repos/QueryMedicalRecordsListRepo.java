package sentia.aryamba.clinic_mgmt.modules.patientreports.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.QueryMedicalRecordsListReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.projs.MedicalRecordListItemProj;

public interface QueryMedicalRecordsListRepo {
    PagedDbRes<MedicalRecordListItemProj> queryMedicalRecordsList(Long facilityId, QueryMedicalRecordsListReq req);
}
