package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Builder
public class MedicalHistoryOverviewResponse {

    private CategorySummary pastHistory;

    private CategorySummary surgicalHistory;

    private CategorySummary familyHistory;

    private CategorySummary personalHistory;

    private CategorySummary drugAllergies;

    private CategorySummary currentMedications;
}
