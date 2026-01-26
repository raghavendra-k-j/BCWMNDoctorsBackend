package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Application Level Payment Gateway Configuration
 * Code Review: COMPLETED
 */
@Getter
@Component
public class AppPgConfig {

    public static final int RECEIPT_NUMBER_MAX_LENGTH = 40;
    public static final int ORDER_NOTES_MAX_ITEMS = 15;

    @Value("${pg.razorpay.min-supported-amount:1}")
    private BigDecimal razorpayMinSupportedAmount;

    @Value("${pg.razorpay.max-supported-amount:10000}")
    private BigDecimal razorpayMaxSupportedAmount;
}