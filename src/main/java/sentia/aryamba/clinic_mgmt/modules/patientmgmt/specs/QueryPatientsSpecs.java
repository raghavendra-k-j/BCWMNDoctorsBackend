package sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QueryPatientsSpecs {
    private Integer pageNumber;
    private Integer pageSize;
    private String searchQuery;
    private Boolean isActive;
    private Long facilityId;
    private Long branchId;
}