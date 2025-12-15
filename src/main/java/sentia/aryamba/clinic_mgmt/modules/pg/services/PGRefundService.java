package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PGRefundRes;

import java.math.BigDecimal;

/**
 * Service for interacting with Razorpay refund API.
 * 
 * <p>This service handles the actual communication with Razorpay.
 * It does NOT handle retry logic or status tracking - that's done by
 * the {@link sentia.aryamba.clinic_mgmt.modules.appointments.scheduler.RefundProcessingScheduler}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PGRefundService {

    private final RazorpayClient razorpayClient;

    /**
     * Initiates a refund through Razorpay.
     * 
     * @param paymentId The Razorpay payment ID (pay_xxx format)
     * @param amount Amount to refund in rupees
     * @param receiptId Internal reference for tracking
     * @return Response with refund status and PG refund ID
     */
    public PGRefundRes initiateRefund(String paymentId, BigDecimal amount, String receiptId) {
        log.debug("Initiating refund for paymentId: {}, amount: {}, receiptId: {}", 
                paymentId, amount, receiptId);

        if (paymentId == null || paymentId.isBlank()) {
            return PGRefundRes.builder()
                    .accepted(false)
                    .errorMessage("Payment ID is required for refund")
                    .build();
        }

        try {
            JSONObject refundRequest = new JSONObject();
            
            // Amount in paise (Razorpay uses smallest currency unit)
            long amountPaise = amount.multiply(new BigDecimal(100)).longValue();
            refundRequest.put("amount", amountPaise);
            
            // Optional: Add notes for tracking
            JSONObject notes = new JSONObject();
            notes.put("receipt_id", receiptId);
            refundRequest.put("notes", notes);
            
            // Speed: "optimum" (default) or "normal"
            refundRequest.put("speed", "optimum");

            Refund refund = razorpayClient.payments.refund(paymentId, refundRequest);
            
            String refundId = (String) refund.get("id");
            String status = (String) refund.get("status");
            
            log.info("Refund initiated successfully - refundId: {}, status: {}, paymentId: {}", 
                    refundId, status, paymentId);

            return PGRefundRes.builder()
                    .accepted(true)
                    .refundId(refundId)
                    .status(status)
                    .amount(amount)
                    .rawResponse(refund.toString())
                    .build();

        } catch (RazorpayException e) {
            log.error("Razorpay refund failed for paymentId: {}", paymentId, e);
            return PGRefundRes.builder()
                    .accepted(false)
                    .errorMessage("Razorpay error: " + e.getMessage())
                    .rawResponse(e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error while initiating refund for paymentId: {}", paymentId, e);
            return PGRefundRes.builder()
                    .accepted(false)
                    .errorMessage("Unexpected error: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Initiates a refund using the refund entity.
     * Convenience method that extracts payment ID from related payment record.
     * 
     * @param refundEntity The refund entity
     * @param pgPaymentId The PG payment ID from the original payment
     * @return Response with refund status
     */
    public PGRefundRes initiateRefund(ApptRefundEntity refundEntity, String pgPaymentId) {
        return initiateRefund(
                pgPaymentId,
                refundEntity.getRefundAmount(),
                refundEntity.getRefundUid()
        );
    }

    /**
     * Fetches the current status of a refund from Razorpay.
     * Can be used to poll for refund completion.
     * 
     * @param refundId The Razorpay refund ID
     * @return Response with current status
     */
    public PGRefundRes fetchRefundStatus(String refundId) {
        log.debug("Fetching refund status for refundId: {}", refundId);

        try {
            Refund refund = razorpayClient.refunds.fetch(refundId);
            String status = (String) refund.get("status");
            
            log.debug("Refund status fetched - refundId: {}, status: {}", refundId, status);

            return PGRefundRes.builder()
                    .accepted(true)
                    .refundId(refundId)
                    .status(status)
                    .rawResponse(refund.toString())
                    .build();

        } catch (RazorpayException e) {
            log.error("Failed to fetch refund status for refundId: {}", refundId, e);
            return PGRefundRes.builder()
                    .accepted(false)
                    .refundId(refundId)
                    .errorMessage("Failed to fetch status: " + e.getMessage())
                    .build();
        }
    }
}
