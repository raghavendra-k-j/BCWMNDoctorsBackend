package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DeactivateEntityRequestPatientReport {

    @TrimmedSize(max = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String reason;
}

