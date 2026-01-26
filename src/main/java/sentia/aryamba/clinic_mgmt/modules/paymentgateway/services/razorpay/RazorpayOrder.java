package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * DTO representing a Razorpay Order.
 * <a href="https://razorpay.com/docs/api/orders/entity/?preferred-country=IN">View Details</a>
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayOrder {
    private String id;
    private Integer amount;
    private Integer amountPaid;
    private String receipt;
    private RazorpayOrderStatus status;
    private Map<String, String> notes;
}
