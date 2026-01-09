package sentia.aryamba.clinic_mgmt.modules.pg.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Validated
public class RzpAmtUtil {

    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    /**
     * Converts Paise to Rupees.
     * e.g., 2050 -> 20.50
     */
    public BigDecimal toBigDecimal(@NotNull Integer amountInPaise) {
        return BigDecimal.valueOf(amountInPaise).movePointLeft(2);
    }

    /**
     * Converts Rupees to Paise.
     * e.g., 20.556 -> 2056
     */
    public Integer toPaise(@NotNull BigDecimal amount) {
        return amount.multiply(HUNDRED)
                .setScale(0, ROUNDING_MODE)
                .intValue();
    }
}