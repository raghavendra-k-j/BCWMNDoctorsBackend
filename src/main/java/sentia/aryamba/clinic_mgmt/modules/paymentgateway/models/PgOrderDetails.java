package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;

import java.util.List;

/**
 * Composite model containing the order details and its associated payment attempts.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PgOrderDetails {
    private PgOrder order;
    private List<PgPayment> payments;

    public PgPayment getSuccessfulPayment() {
        if (CollectionUtils.isEmpty(payments)) {
            return null;
        }

        // Filter for Authorized or Captured payments
        List<PgPayment> successfulPayments = payments
                .stream()
                .filter(p ->
                        PgPaymentStatus.AUTHORIZED.equals(p.getStatus()) ||
                                PgPaymentStatus.CAPTURED.equals(p.getStatus()) ||
                                p.isCaptured()
                ).toList();

        // If more than one exists, it's a data anomaly -> Throw
        if (successfulPayments.size() > 1) {
            var ex = new DataIntegrityException("Multiple successful payments found for a single order.");
            ex.addDataItem("successfulPaymentCount", successfulPayments.size());
            ex.addDataItem("orderId", order.getPgOrderId());
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }

        // Return the single payment or null if none found
        return successfulPayments.isEmpty() ? null : successfulPayments.get(0);
    }
}
