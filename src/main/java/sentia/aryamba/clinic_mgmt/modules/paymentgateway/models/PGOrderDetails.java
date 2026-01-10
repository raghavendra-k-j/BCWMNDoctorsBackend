package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Composite model containing the order details and its associated payment attempts.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PGOrderDetails {

    /** The main order object */
    private PGOrder order;

    /** List of payment attempts for this order */
    private List<PGPayment> payments;
}
