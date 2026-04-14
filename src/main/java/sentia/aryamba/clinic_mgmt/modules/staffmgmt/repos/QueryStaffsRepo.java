package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

public interface QueryStaffsRepo {

    /**
     * Queries staff list items for the given facility scope and canonical criteria.
     * Filtering, search, sorting, and paging are handled at the repository layer.
     */
    PagedDbRes<StaffListItem> queryStaffs(Long facilityId, StaffListQueryCriteria criteria);
}
