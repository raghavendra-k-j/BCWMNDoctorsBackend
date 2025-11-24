package sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

@Getter
@AllArgsConstructor
public class QueryPatientsSpecs {
    private List<SortCriteria> sort;
    private Integer pageNumber;
    private Integer pageSize;
    private String searchQuery;
    private Boolean isActive;
    private Boolean hasRisks;
    private Long facilityId;
    private Long branchId;
}