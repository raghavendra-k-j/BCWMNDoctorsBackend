package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * DTO representing a Razorpay Payment.
 * Maps selective fields from the Razorpay API response.
 * https://razorpay.com/docs/api/payments/entity
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayPayment {

    private String id;

    private Integer amount;

    private RazorpayPaymentStatus status;

    private String method;

    @JsonProperty("amount_refunded")
    private Integer amountRefunded;

    @JsonProperty("refund_status")
    private RazorpayPaymentRefundStatus refundStatus;

    private Boolean captured;

    private Integer fee;

    @JsonProperty("error_code")
    private String errorCode;

    @JsonProperty("error_description")
    private String errorDescription;

    @JsonProperty("error_source")
    private String errorSource;

    @JsonProperty("error_step")
    private String errorStep;

    @JsonProperty("error_reason")
    private String errorReason;

    @JsonProperty("created_at")
    private Date createdAt;
}
