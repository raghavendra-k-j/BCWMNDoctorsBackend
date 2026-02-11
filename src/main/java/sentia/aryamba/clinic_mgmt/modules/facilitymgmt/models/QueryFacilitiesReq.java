package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

/**
 * Request object for querying facilities.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
public class QueryFacilitiesReq extends SearchablePagedReq {
    private Boolean isActive;
    private List<SortCriteria> sort;
}
