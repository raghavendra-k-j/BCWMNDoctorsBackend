package sentia.aryamba.clinic_mgmt.modules.facility_branch.repository;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.specs.QueryBranchesSpecs;

/**
 * Custom Branch Query Repository for Complex Queries.
 * Code Review: COMPLETED
 */
public interface QueryBranchesRepo {
    PagedDbRes<BranchListItem> queryBranches(QueryBranchesSpecs specs);
}