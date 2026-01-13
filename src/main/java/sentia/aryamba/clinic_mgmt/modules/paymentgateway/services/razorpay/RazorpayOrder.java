package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO representing a Razorpay Order.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayOrder {
    private String id;

    private Integer amount;
    private Integer amountPaid;
    private Integer amountDue;

    private String receipt;
    private RazorpayOrderStatus status;

    private Integer attempts;
    private Map<String, String> notes;
}
