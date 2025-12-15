package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.math.BigDecimal;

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

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CancelApptReq {

    @JsonIgnore
    @Schema(hidden = true)
    private Long apptId;

    @NotBlank
    @TrimmedSize(max = ApptConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;

    /**
     * Staff-provided custom refund amount (optional, ignored for patients).
     * Only used if staffCanEditRefund config is true.
     */
    @PositiveOrZero
    @Schema(description = "Custom refund amount (staff only)")
    private BigDecimal customRefundAmount;

    /**
     * Staff can waive processing fee for hospital mistake scenarios.
     */
    @Schema(description = "Waive processing fee (staff only)")
    private Boolean waiveProcessingFee;
}
