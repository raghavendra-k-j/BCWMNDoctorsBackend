package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalHistoryListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private Integer medHistoryId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;

    private String pastHistory;
    private Boolean pastHistoryHasRisk;
    private String personalHistory;
    private Boolean personalHistoryHasRisk;
    private String familyHistory;
    private Boolean familyHistoryHasRisk;
    private String presentMedication;
    private String allergies;
    private String surgicalHistory;

    // Audit
    private LocalDateTime createdAt;
}
