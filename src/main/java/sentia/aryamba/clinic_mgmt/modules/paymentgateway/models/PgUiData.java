package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payment Gateway UI DTO, Holds the data required for payment processing by the client.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PgUiData {
    /**
     * Payment Gateway Key (public key for client-side)
     */
    private String pgKey;
}
