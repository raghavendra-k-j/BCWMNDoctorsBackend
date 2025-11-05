// file: src/main/java/sentia/aryamba/clinic_mgmt/modules/usermgmt/repos/QueryRolesRepo.java
package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import java.util.List;

import org.springframework.stereotype.Repository;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.RoleListItem;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.specs.LookUpRolesSpecs;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.specs.QueryRolesSpecs;


@Repository
public interface QueryRolesRepo {
    List<RoleBase> lookupRoles(LookUpRolesSpecs specs);

    PagedDbRes<RoleListItem> queryRoles(QueryRolesSpecs specs);
}
