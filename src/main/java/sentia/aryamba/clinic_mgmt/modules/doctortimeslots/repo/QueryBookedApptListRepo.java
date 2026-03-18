package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.repo;

import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

public interface QueryBookedApptListRepo {
    PagedDbRes<ApptListItemProj> queryApptList(boolean isActorPatient, boolean isActorDoctor, Long facilityId);


}
