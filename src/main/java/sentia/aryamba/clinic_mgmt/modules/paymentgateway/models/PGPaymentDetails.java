package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Composite model containing payment details and its associated refunds.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGPaymentDetails {

    /** The payment object */
    private PGPayment payment;

    /** List of refunds for this payment */
    private List<PGRefund> refunds;
}
