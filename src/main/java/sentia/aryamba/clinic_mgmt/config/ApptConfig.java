package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Application level appointment configurations
 */
@Getter
@Component
public class ApptConfig {

    public static final String APPT_PG_APPT_ID_KEY = "appointmentId";
    public static final String APPT_PG_PAYMENT_ID_KEY = "appointmentPaymentId";

    /**
     * Minimum amount in INR required for payment gateway order.
     * Amounts below this will be rejected.
     * Default: ₹1
     */
    @Value("${appointment.payment.min-pg-amount:1}")
    private final BigDecimal apptMinPgAmt = BigDecimal.ONE;

    /**
     * Maximum amount in INR allowed for payment gateway order.
     * Amounts above this will be rejected.
     * Default: ₹1,00,000
     */
    @Value("${appointment.payment.max-pg-amount:100000}")
    private final BigDecimal apptMaxPgAmt = new BigDecimal("100000");


}
