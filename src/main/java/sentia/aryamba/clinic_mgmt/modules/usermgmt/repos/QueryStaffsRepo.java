package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.specs.QueryStaffSpecs;

public interface QueryStaffsRepo {
    PagedDbRes<StaffListItem> queryStaffs(QueryStaffSpecs specs);
}
