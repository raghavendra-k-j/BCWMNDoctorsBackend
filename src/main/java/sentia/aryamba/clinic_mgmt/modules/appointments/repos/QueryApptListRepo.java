package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

public interface QueryApptListRepo {
    PagedDbRes<ApptListItemProj> queryApptList(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch);
    ApptDerivedStatusCount getStatusCounts(Long facilityId, QueryApptListReq req, boolean includeDoctorSearch);
}