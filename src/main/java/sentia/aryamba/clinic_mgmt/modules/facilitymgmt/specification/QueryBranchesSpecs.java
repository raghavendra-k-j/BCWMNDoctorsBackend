package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

/**
 * Specifications for querying branches.
 * Code Review: COMPLETED
 */
@Getter
@Builder
@AllArgsConstructor
public class QueryBranchesSpecs {
    private int pageNumber;
    private int pageSize;
    private String searchQuery;
    private Long facilityId;
    private Boolean isActive;
    private List<SortCriteria> sort;
}
