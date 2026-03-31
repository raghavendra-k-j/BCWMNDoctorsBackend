package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationReasonConst;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CancelMultipleApptReq {

    private List<Long> apptIdList;

    @NotBlank
    @TrimmedSize(max = ApptCancellationReasonConst.REASON_CODE_MAX_LENGTH)
    private String reasonCode;

    @NotBlank
    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;

}
