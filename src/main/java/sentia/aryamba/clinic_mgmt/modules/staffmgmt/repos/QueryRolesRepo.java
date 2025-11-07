// file: src/main/java/sentia/aryamba/clinic_mgmt/modules/staffmgmt/repos/QueryRolesRepo.java
package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import java.util.List;

import org.springframework.stereotype.Repository;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.LookUpRolesSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryRolesSpecs;


@Repository
public interface QueryRolesRepo {
    List<RoleBase> lookupRoles(LookUpRolesSpecs specs);

    PagedDbRes<RoleListItem> queryRoles(QueryRolesSpecs specs);
}
