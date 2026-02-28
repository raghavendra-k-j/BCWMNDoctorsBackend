package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VisitCategoryMedHistorySummaryReq {
    private String patientId;

    @NotNull
    private VisitCategory visitCategory;

    private MedHistoryCategory category;

    private Long excludeVisitId;
}