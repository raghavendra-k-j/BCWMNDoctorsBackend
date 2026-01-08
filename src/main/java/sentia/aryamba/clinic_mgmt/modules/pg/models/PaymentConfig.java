package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payment Config DTO, Holds the data required for payment processing by the client.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PaymentConfig {

    /** Base URL for the payment gateway */
    private String pgBaseUrl;

    /** Payment Gateway Key */
    private String pgKey;

    /** Theme Color for the payment gateway ui */
    private String themeColor;
}
