package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.pg.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderRes;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Service responsible for creating payment orders via Razorpay.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class CreatePGOrderService {

    private final RazorpayClientFactory razorpayClientFactory;

    /**
     * Creates a payment order with the payment gateway.
     *
     * @param facilityId The facility ID for which the order is created
     * @param req validated payment order request
     * @return response containing the gateway order ID
     */
    public CreatePGOrderRes createOrder(Long facilityId, @NotNull @Validated CreatePGOrderReq req) {
        // Basic Trim and Validate request
        StringTrimmer.trimAllStringsToNull(req);
        req.validateAmount();

        try {
            // Get facility-specific client
            RazorpayClient razorpayClient = razorpayClientFactory.createClient(facilityId);

            // Razorpay expects amount in paise
            long amountPaise = req.getAmount().multiply(BigDecimal.valueOf(100)).longValue();

            // Prepare order request payload
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", req.getReceiptId());
            orderRequest.put("payment_capture", 1);

            // Add optional notes if provided
            Map<String, String> notes = req.getNotes();
            if (!CollectionUtils.isEmpty(notes)) {
                orderRequest.put("notes", new JSONObject(notes));
            }

            // Create order via Razorpay SDK
            Order order = razorpayClient.orders.create(orderRequest);

            // Prepare and return response
            CreatePGOrderRes res = new CreatePGOrderRes();
            res.setOrderId(order.get("id"));
            return res;
        } catch (RazorpayException rpe) {
            log.error("Razorpay order creation failed", rpe);
            PaymentGatewayException ex = new PaymentGatewayException(
                    "Razorpay order creation failed",
                    "Payment processing error",
                    "Unable to create payment order. Please try again."
            );
            ex.setCause(rpe);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        } catch (Exception e) {
            log.error("Unexpected error while creating PG order", e);
            PaymentGatewayException ex = new PaymentGatewayException(
                    "Unexpected error during payment order creation",
                    "Payment processing error",
                    "Unable to create payment order. Please try again."
            );
            ex.setCause(e);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }
    }
}
