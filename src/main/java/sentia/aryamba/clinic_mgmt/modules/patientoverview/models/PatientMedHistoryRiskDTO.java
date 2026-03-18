package sentia.aryamba.clinic_mgmt.modules.patientoverview.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PatientMedHistoryRiskDTO {

    private Long patientMedHistoryId;
    private Long medHistoryMasterId;
    private String patientId;
    private String name;
    private String planOfManagement;
    private Boolean isRisk;
    private String since;
    private String selectedOptions;

    public PatientMedHistoryRiskDTO(Long patientMedHistoryId,
                                    Long medHistoryMasterId,
                                    String patientId,
                                    String name,
                                    String planOfManagement,Boolean isRisk, String since, String selectedOptions) {
        this.patientMedHistoryId = patientMedHistoryId;
        this.medHistoryMasterId = medHistoryMasterId;
        this.patientId = patientId;
        this.name = name;
        this.planOfManagement = planOfManagement;
        this.isRisk = isRisk;
        this.since = since;
        this.selectedOptions = selectedOptions;
    }
}
