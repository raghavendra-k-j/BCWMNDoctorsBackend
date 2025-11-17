package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.config.PGConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderRes;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreatePGOrderService {

    private final PGConfig pgConfig;
    // Optional injected client useful for tests; if not present, we'll build one from PGConfig
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.razorpay.RazorpayClient injectedClient;

    public CreatePGOrderRes createOrder(CreatePGOrderReq req) {
        if (req == null) throw HttpException.badRequest("PG order request required");
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw HttpException.badRequest("Invalid amount for PG order");
        }
        if (req.getReceiptId() == null || req.getReceiptId().isEmpty()) {
            throw HttpException.badRequest("receiptId is required");
        }

        String keyId = pgConfig.getKeyId();
        String keySecret = pgConfig.getKeySecret();
        try {
            RazorpayClient client = injectedClient != null ? injectedClient : new RazorpayClient(keyId, keySecret);

            JSONObject orderRequest = new JSONObject();
            // Razorpay expects amount in the smallest currency unit (paise for INR)
            long amountPaise = req.getAmount().multiply(new BigDecimal(100)).longValue();
            orderRequest.put("amount", amountPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", req.getReceiptId());
            // Auto-capture the payment by default
            orderRequest.put("payment_capture", 1);

            Order order = client.orders.create(orderRequest);
            CreatePGOrderRes res = new CreatePGOrderRes();
            res.setOrderId((String) order.get("id"));
            return res;
        } catch (RazorpayException rpe) {
            log.error("Razorpay order creation failed", rpe);
            throw HttpException.serverError("Failed to create payment order");
        } catch (Exception e) {
            log.error("Unexpected error while creating PG order", e);
            throw HttpException.serverError("Failed to create payment order");
        }
    }
}
