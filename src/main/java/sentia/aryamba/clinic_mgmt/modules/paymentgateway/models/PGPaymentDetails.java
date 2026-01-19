package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Composite model containing payment details and its associated refunds.
 * Code Review: COMPLETED
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGPaymentDetails {
    private PGPayment payment;
    private List<PGRefund> refunds;
}
