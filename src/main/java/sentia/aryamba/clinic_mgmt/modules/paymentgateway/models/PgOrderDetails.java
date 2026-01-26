package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;

import java.util.List;

/**
 * Composite model containing the order details and its associated payment attempts.
 * Refactored: Computes successful payment once and abstracts raw payment list.
 */
@AllArgsConstructor
public class PgOrderDetails {

    @Getter
    private PgOrder order;

    // Abstracted: Hidden from the end consumer to prevent direct manipulation
    private List<PgPayment> payments;

    // The pre-computed result
    @Getter
    private PgPayment successfulPayment;

    /**
     * Primary constructor to use when fetching data.
     * It automatically triggers the computation of the successful payment.
     */
    public PgOrderDetails(PgOrder order, List<PgPayment> payments) {
        this.order = order;
        this.payments = payments;
        this.successfulPayment = computeSuccessfulPayment();
    }

    /**
     * Internal logic to find the single valid payment.
     */
    private PgPayment computeSuccessfulPayment() {
        if (CollectionUtils.isEmpty(payments)) {
            return null;
        }

        // Consider AUTHORIZED, CAPTURED, or explicitly marked as captured
        List<PgPayment> successfulPayments = payments.stream()
                .filter(p -> PgPaymentStatus.AUTHORIZED.equals(p.getStatus()) ||
                        PgPaymentStatus.CAPTURED.equals(p.getStatus()) ||
                        p.isCaptured())
                .toList();

        if (successfulPayments.size() > 1) {
            var ex = new DataIntegrityException("Multiple successful payments found for a single order.");
            ex.addDataItem("successfulPaymentCount", successfulPayments.size());
            ex.addDataItem("orderId", order != null ? order.getPgOrderId() : "N/A");
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }

        return successfulPayments.isEmpty() ? null : successfulPayments.get(0);
    }
}