package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationConst;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CancelApptReq {

    @NotNull
    private Long apptId;

    @NotBlank
    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;

}
