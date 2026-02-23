package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryMedHistoryMasterSpecs extends SearchablePagedReq {
    private Long facilityId;
    private List<MedHistoryCategory> category;
}