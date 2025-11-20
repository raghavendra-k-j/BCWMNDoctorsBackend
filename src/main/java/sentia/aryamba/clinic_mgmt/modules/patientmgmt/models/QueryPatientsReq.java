package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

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
public class QueryPatientsReq extends PagedReq {
    private String searchQuery;
    private Boolean isActive;
    private Boolean hasRisks;
    private List<SortCriteria> sort;
}
