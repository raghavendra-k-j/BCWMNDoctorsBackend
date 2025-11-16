package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.specs.QueryApptsSpecs;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;

public interface QueryApptsRepo  {
	PagedDbRes<ApptListItem> queryAppts(QueryApptsSpecs specs);

}
