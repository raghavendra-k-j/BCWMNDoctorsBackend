package sentia.aryamba.clinic_mgmt.modules.paymentgateway.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payment Gateway UI DTO, Holds the data required for payment processing by the client.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PgUiConfig {

    /**
     * Base URL for the payment gateway
     */
    private String pgBaseUrl;

    /**
     * Payment Gateway Key (public key for client-side)
     */
    private String pgKey;

    /**
     * Theme Color for the payment gateway UI
     */
    private String themeColor;
}
