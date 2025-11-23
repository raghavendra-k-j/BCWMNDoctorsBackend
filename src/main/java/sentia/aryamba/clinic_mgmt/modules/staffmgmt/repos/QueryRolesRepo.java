package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.LookupRolesReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryRolesReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleListItem;

import java.util.List;

@Repository
public interface QueryRolesRepo {
    List<RoleBase> lookupRoles(LookupRolesReq req);

    PagedDbRes<RoleListItem> queryRoles(QueryRolesReq req);
}
