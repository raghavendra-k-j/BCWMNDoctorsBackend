package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

/**
 * Specifications for querying facilities.
 * Code Review: COMPLETED
 */
@Getter
@Builder
@AllArgsConstructor
public class QueryFacilitiesSpecs {
    private int pageNumber;
    private int pageSize;
    private String searchQuery;
    private Boolean isActive;
    private List<SortCriteria> sort;
}
