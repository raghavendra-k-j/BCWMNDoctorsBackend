package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryStaffSpecs;

public interface QueryStaffsRepo {
    PagedDbRes<StaffListItem> queryStaffs(QueryStaffSpecs specs);
}
