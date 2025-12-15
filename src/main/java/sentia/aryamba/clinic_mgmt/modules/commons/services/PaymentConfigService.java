package sentia.aryamba.clinic_mgmt.modules.commons.services;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Application-level payment configuration properties.
 */
@Getter
@Component
public class PaymentConfigService {


    /**
     * Minimum amount in INR) required for payment gateway order.
     * Amounts below this will be rejected.
     * Default: ₹1
     */
    @Value("${appointment.payment.min-pg-amount:1}")
    private final BigDecimal apptMinPgAmt = BigDecimal.ONE;

    /**
     * Maximum amount in INR allowed for payment gateway order.
     * Amounts above this will be rejected.
     * Default: ₹1000000
     */
    @Value("${appointment.payment.max-pg-amount:1000000}")
    private final BigDecimal apptMaxPgAmt = new BigDecimal("1000000");


}
