package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

public interface QueryStaffsRepo {
    PagedDbRes<StaffListItem> queryStaffs(QueryStaffsReq req);
}
