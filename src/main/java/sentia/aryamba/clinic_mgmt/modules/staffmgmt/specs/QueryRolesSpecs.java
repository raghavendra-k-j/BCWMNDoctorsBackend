package sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryRolesSpecs extends PagedReq {
    private String searchQuery;
    private Long facilityId;
    private Long branchId;
    private List<RoleType> roleTypes;
    private Boolean isActive;
}