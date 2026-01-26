package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppPaymentConfig;

import java.math.BigDecimal;

/**
 * Application level amount utility service
 * Handles only INR currency and Indian transactions
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class AppAmtUtils {

    private final AppPaymentConfig appPaymentConfig;

    /**
     * Formats the amount for display.
     * If the amount has no fractional part, it is returned as an integer string.
     * Otherwise, it is returned with two decimal places.
     * Example: 100.00 -> "100", 99.50 -> "99.50"
     * Code Review: COMPLETED
     */
    public String fmtAmount(@NotNull BigDecimal amount) {
        BigDecimal rounded = roundAmount(amount);
        if (rounded.scale() <= 0 || rounded.stripTrailingZeros().scale() <= 0) {
            return String.valueOf(rounded.toBigInteger());
        }
        return rounded.toPlainString();
    }

    /**
     * Formats the amount with the Indian Rupee symbol for display.
     * Example: 100.00 -> "₹100", 99.50 -> "₹99.50"
     * Code Review: COMPLETED
     */
    public String fmtAmountWithSymbol(@NotNull BigDecimal amount) {
        return appPaymentConfig.getCurrencySymbol() + fmtAmount(amount);
    }

    /**
     * Converts amount from major units (rupees) to minor units (paise).
     * Example: 100.00 -> 10000, 99.50 -> 9950
     * Used for payment gateway integrations that require amounts in paise.
     * Code Review: COMPLETED
     */
    public int amountMajorToMinor(@NotNull BigDecimal amount) {
        BigDecimal amountInMinor = amount.multiply(appPaymentConfig.getHundred());
        BigDecimal rounded = amountInMinor.setScale(0, appPaymentConfig.getRoundingMode());
        return rounded.intValueExact();
    }

    /**
     * Converts amount from minor units (paise) to major units (rupees).
     * Example: 10000 -> 100.00, 9950 -> 99.50
     * Used to convert payment gateway responses back to rupees.
     * Code Review: COMPLETED
     */
    public BigDecimal amountMinorToMajor(int amountInMinor) {
        BigDecimal amount = new BigDecimal(amountInMinor);
        return amount.divide(appPaymentConfig.getHundred(), appPaymentConfig.getDecimalPlaces(), appPaymentConfig.getRoundingMode());
    }

    /**
     * Nullable version of {@link #amountMinorToMajor(int)}.
     * Returns null if input is null, otherwise converts minor to major.
     * Code Review: COMPLETED
     */
    public BigDecimal amountMinorToMajorNullable(Integer amountInMinor) {
        if (amountInMinor == null) {
            return null;
        }
        return amountMinorToMajor(amountInMinor);
    }


    /**
     * Validates if the amount is positive and non-zero.
     * Returns true if amount > 0, false otherwise.
     * Code Review: COMPLETED
     */
    public boolean isPositiveAmount(@NotNull BigDecimal amount) {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Validates if the amount is non-negative (zero or positive).
     * Returns true if amount >= 0, false otherwise.
     * Code Review: COMPLETED
     */
    public boolean isNonNegativeAmount(@NotNull BigDecimal amount) {
        return amount.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * Rounds the amount according to configured decimal places and rounding mode.
     * Example: 99.556 -> 99.56 (with HALF_UP), 99.554 -> 99.55
     * Code Review: COMPLETED
     */
    public BigDecimal roundAmount(@NotNull BigDecimal amount) {
        return amount.setScale(appPaymentConfig.getDecimalPlaces(), appPaymentConfig.getRoundingMode());
    }

    /**
     * Checks if the amount is within the provided range (Inclusive).
     * Returns true if min <= amount <= max.
     * Code Review: COMPLETED
     */
    public boolean isWithinRange(@NotNull BigDecimal amount, @NotNull BigDecimal min, @NotNull BigDecimal max) {
        return amount.compareTo(min) >= 0 && amount.compareTo(max) <= 0;
    }

}