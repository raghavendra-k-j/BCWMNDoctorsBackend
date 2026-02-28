package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryMedHistoryReq extends SearchablePagedReq {
    private List<MedHistoryCategory> categories;
    private Boolean isActive;
    private Boolean displayDefault;
    private List<SortCriteria> sortCriteria;
    private Boolean ignorePagination;
}