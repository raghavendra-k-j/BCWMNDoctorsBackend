package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * DTO representing a Razorpay Order.
 * This is the Razorpay-specific model that captures all fields from the Razorpay API.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RazorpayOrder {

    private String id;

    private String entity;

    /** Amount in paise */
    private Integer amount;

    /** Amount paid in paise */
    @JsonProperty("amount_paid")
    private Integer amountPaid;

    /** Amount due in paise */
    @JsonProperty("amount_due")
    private Integer amountDue;

    private String currency;

    private String receipt;

    @JsonProperty("offer_id")
    private String offerId;

    private List<String> offers;

    private RazorpayOrderStatus status;

    private Integer attempts;

    private Map<String, String> notes;

    /** Creation timestamp */
    @JsonProperty("created_at")
    private Date createdAt;
}
