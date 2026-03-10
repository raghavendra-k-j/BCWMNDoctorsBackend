package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Success Result of Accept Payment Operation
 * Where payment is accepted successfully and appointment is confirmed
 * This is an idempotent operation and does not guarantee that appointment was not confirmed earlier
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class AcceptPaymentSuccessResult extends AcceptPaymentResult {
    private String pgPaymentId;
    private BigDecimal pgFee;
    private LocalDateTime paidAt;
}