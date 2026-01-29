package sentia.aryamba.clinic_mgmt.modules.facility_branch.models;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

/**
 * DTO model for representing the query branches list request
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
public class QueryBranchesReq extends SearchablePagedReq {
    @NotNull
    private Long facilityId;
    private Boolean isActive;
    private List<SortCriteria> sort;
}