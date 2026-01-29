package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specification.QueryBranchesSpecs;

/**
 * Custom Branch Query Repository for Complex Queries.
 * Code Review: COMPLETED
 */
public interface QueryBranchesRepo {
    PagedDbRes<BranchListItem> queryBranches(QueryBranchesSpecs specs);
}