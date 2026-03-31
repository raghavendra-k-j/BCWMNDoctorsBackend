package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationReasonConst;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CancelApptReq {

    private Long apptId;

    @NotBlank
    @TrimmedSize(max = ApptCancellationReasonConst.REASON_CODE_MAX_LENGTH)
    private String reasonCode;

    @NotBlank
    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;

    @PositiveOrZero
    @Digits(integer = EntityConst.AMOUNT_MAX_PRECISION - EntityConst.AMOUNT_MAX_SCALE, fraction = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal customRefundAmount;

}
