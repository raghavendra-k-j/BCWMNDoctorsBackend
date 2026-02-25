package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedHistorySummaryListReq {
    private String patientId;
    private MedHistoryCategory category;
}
