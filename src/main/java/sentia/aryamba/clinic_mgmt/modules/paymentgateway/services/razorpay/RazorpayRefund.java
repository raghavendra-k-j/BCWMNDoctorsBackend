package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * DTO representing a Razorpay Refund.
 * https://razorpay.com/docs/api/refunds/entity
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayRefund {

    private String id;

    private Integer amount;

    @JsonProperty("payment_id")
    private String paymentId;

    private RazorpayRefundStatus status;

    @JsonProperty("created_at")
    private Date createdAt;
}
