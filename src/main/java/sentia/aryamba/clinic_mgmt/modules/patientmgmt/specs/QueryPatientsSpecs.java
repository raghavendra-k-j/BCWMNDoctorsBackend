package sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class QueryPatientsSpecs {
    private List<SortCriteria> sort;
    private Integer pageNumber;
    private Integer pageSize;
    private String searchQuery;
    private Boolean isActive;
    private Boolean hasRisks;
    private Long facilityId;
    private Long branchId;


    private LocalDate fromDate;
    private LocalDate toDate;

    private Integer minAgeInMonths;
    private Integer maxAgeInMonths;

}