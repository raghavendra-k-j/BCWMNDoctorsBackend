package sentia.aryamba.clinic_mgmt.modules.pg.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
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

    private String entity;

    private Integer amount;

    @JsonProperty("amount_paid")
    private Integer amountPaid;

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

    @JsonProperty("created_at")
    private Integer createdAt;
}