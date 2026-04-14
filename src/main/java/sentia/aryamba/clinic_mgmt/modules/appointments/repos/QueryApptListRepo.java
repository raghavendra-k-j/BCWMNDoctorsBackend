package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

/**
 * Code Review: COMPLETED
 */
public interface QueryApptListRepo {
    PagedDbRes<ApptListItemProj> queryApptList(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria);

    ApptDerivedStatusCount getStatusCounts(boolean isActorPatient, boolean isActorDoctor, Long facilityId, ApptListQueryCriteria criteria);
}
