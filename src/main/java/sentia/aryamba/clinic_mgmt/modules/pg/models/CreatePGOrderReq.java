package sentia.aryamba.clinic_mgmt.modules.pg.models;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreatePGOrderReq {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Amount must be at least 1.00 INR")
    private BigDecimal amount;

    @NotNull(message = "Receipt ID is required")
    @Size(max = 40, message = "Receipt ID must be max 40 characters")
    private String receiptId;

    @Size(max = 15, message = "Notes can have maximum 15 entries")
    private Map<String, String> notes;
}
