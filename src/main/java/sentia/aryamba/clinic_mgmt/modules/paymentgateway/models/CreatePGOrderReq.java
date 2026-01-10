package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.constants.PGConstants;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Domain request model for creating a payment gateway order.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CreatePGOrderReq {

    /**
     * Amount in Rupees (e.g., 100.00 = ₹100).
     */
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    /**
     * Unique receipt identifier for the order.
     */
    @NotBlank(message = "Receipt ID is required")
    @Size(max = PGConstants.RECEIPT_NUMBER_MAX_LENGTH, message = "Receipt ID must not exceed " + PGConstants.RECEIPT_NUMBER_MAX_LENGTH + " characters")
    private String receiptId;

    /**
     * Optional notes/metadata to attach to the order.
     */
    @Size(max = PGConstants.MAX_NO_ORDER_NOTES_LENGTH, message = "Maximum " + PGConstants.MAX_NO_ORDER_NOTES_LENGTH + " notes allowed")
    private Map<String, String> notes;
}
