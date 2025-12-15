package sentia.aryamba.clinic_mgmt.modules.pg.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.payments.constants.PgConst;

import java.math.BigDecimal;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreatePGOrderReq {

    @NotNull
    private BigDecimal amount;

    @NotBlank
    @TrimmedSize(max = PgConst.RECEIPT_NUMBER_MAX_LENGTH)
    private String receiptId;

    @Size(max = PgConst.MAX_NO_ORDER_NOTES_LENGTH)
    private Map<String, String> notes;

    public void validateAmount() {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null");
        }
        if (amount.compareTo(PgConst.MIN_PG_AMOUNT) < 0) {
            throw new IllegalArgumentException("Amount must be at least " + PgConst.MIN_PG_AMOUNT);
        }
        if (amount.compareTo(PgConst.MAX_PG_AMOUNT) > 0) {
            throw new IllegalArgumentException("Amount must not exceed " + PgConst.MAX_PG_AMOUNT);
        }
    }


}
