package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.PgConfig;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.pg.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderRes;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreatePGOrderService {

    private final PgConfig pgConfig;
    private final PGAmountUtils pgAmountUtils;
    private RazorpayClient razorpayClient;

    @PostConstruct
    public void init() {
        try {
            razorpayClient = new RazorpayClient(
                    pgConfig.getRazorpayKeyId(),
                    pgConfig.getRazorpayKeySecret()
            );
            log.info("RazorpayClient initialized successfully");
        } catch (RazorpayException e) {
            log.error("Failed to initialize RazorpayClient: {}", e.getMessage(), e);
            PaymentGatewayException pgException = new PaymentGatewayException(
                    e.getMessage(),
                    "Payment Gateway Initialization Failed",
                    "Unable to initialize payment gateway. Please contact support."
            );
            pgException.setErrorCode("PG_INIT_FAILED");
            pgException.setSeverity(Severity.CRITICAL);
            throw pgException;
        }
    }

    public CreatePGOrderRes createPGOrder(CreatePGOrderReq req) {
        log.debug("Creating PG order - ReceiptId: {}, Amount: {}",
                req.getReceiptId(), req.getAmount());

        try {
            JSONObject orderRequest = buildOrderRequest(req);
            Order order = razorpayClient.orders.create(orderRequest);

            log.info("Order created successfully - OrderId: {}, ReceiptId: {}",
                    order.get("id"), req.getReceiptId());

            return mapToResponse(order);

        } catch (RazorpayException e) {
            log.error("Razorpay API error - ReceiptId: {}, Error: {}",
                    req.getReceiptId(), e.getMessage(), e);

            PaymentGatewayException pgException = new PaymentGatewayException(
                    e.getMessage(),
                    "Payment Order Creation Failed",
                    "Unable to create payment order. Please try again or contact support."
            );
            pgException.setErrorCode("PG_ORDER_CREATE_FAILED");
            pgException.setSeverity(Severity.CRITICAL);
            throw pgException;

        } catch (Exception e) {
            log.error("Unexpected error - ReceiptId: {}, Error: {}",
                    req.getReceiptId(), e.getMessage(), e);

            PaymentGatewayException pgException = new PaymentGatewayException(
                    e.getMessage(),
                    "Payment Order Creation Failed",
                    "An unexpected error occurred. Please try again."
            );
            pgException.setErrorCode("PG_UNEXPECTED_ERROR");
            pgException.setSeverity(Severity.CRITICAL);
            throw pgException;
        }
    }

    private JSONObject buildOrderRequest(CreatePGOrderReq req) {
        Integer amountInMinorUnits = pgAmountUtils.toMinor(req.getAmount());

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInMinorUnits);
        orderRequest.put("currency", pgAmountUtils.getCurrencyCode());
        orderRequest.put("receipt", req.getReceiptId());

        JSONObject notes = new JSONObject();
        Map<String, String> notesMap = req.getNotes();
        if (notesMap != null && !notesMap.isEmpty()) {
            notesMap.forEach(notes::put);
        }
        orderRequest.put("notes", notes);

        return orderRequest;
    }

    private CreatePGOrderRes mapToResponse(Order order) {
        CreatePGOrderRes res = new CreatePGOrderRes();
        res.setOrderId(order.get("id"));

        Integer amountInPaise = order.get("amount");
        res.setAmount(pgAmountUtils.toMajor(amountInPaise));

        Integer amountPaidInPaise = order.get("amount_paid");
        res.setAmountPaid(pgAmountUtils.toMajor(amountPaidInPaise));

        Integer amountDueInPaise = order.get("amount_due");
        res.setAmountDue(pgAmountUtils.toMajor(amountDueInPaise));

        res.setCurrency(order.get("currency"));
        res.setReceiptId(order.get("receipt"));
        res.setStatus(order.get("status"));
        res.setAttempts(order.get("attempts"));

        return res;
    }

}
