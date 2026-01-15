package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRefundConst;

import java.math.BigDecimal;

/**
 * Request model for cancelling an appointment.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptCancelReq {

    @JsonIgnore
    @Schema(hidden = true)
    private Long apptId;

    /**
     * Reason for cancelling the appointment.
     */
    @NotBlank
    @TrimmedSize(max = ApptConst.CANCELLATION_REASON_MAX_LENGTH)
    private String cancellationReason;

    //#region Staff Override Fields

    /**
     * Staff override: Custom final refund amount (ignored for patients).
     */
    @PositiveOrZero
    private BigDecimal customRefundAmount;

    /**
     * Staff override: Reason for editing the refund amount (ignored for patients).
     */
    @TrimmedSize(max = ApptRefundConst.AMOUNT_EDITED_REASON_MAX_LEN)
    private String amountEditedReason;

    //#endregion
}
