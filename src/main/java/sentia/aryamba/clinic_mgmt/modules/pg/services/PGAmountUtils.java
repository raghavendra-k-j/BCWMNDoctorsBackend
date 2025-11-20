package sentia.aryamba.clinic_mgmt.modules.pg.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class PGAmountUtils {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int CURRENCY_SCALE = 2;
    private static final String CURRENCY_CODE = "INR";

    public Integer toMinor(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        return amount.multiply(HUNDRED).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    public BigDecimal toMajor(Integer minorAmount) {
        if (minorAmount == null) {
            return BigDecimal.ZERO;
        }
        if (minorAmount < 0) {
            throw new IllegalArgumentException("Minor amount cannot be negative");
        }
        return new BigDecimal(minorAmount).divide(HUNDRED, CURRENCY_SCALE, RoundingMode.HALF_UP);
    }

    public String getCurrencyCode() {
        return CURRENCY_CODE;
    }
}
