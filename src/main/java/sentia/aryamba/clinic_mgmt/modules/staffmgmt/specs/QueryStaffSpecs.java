package sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryStaffSpecs extends PagedReq {
    private List<SortCriteria> sort;
    private Long facilityId;
    private Long branchId;
    private String searchQuery;
    private Boolean isActive;
    private List<Long> roleIds;
}
