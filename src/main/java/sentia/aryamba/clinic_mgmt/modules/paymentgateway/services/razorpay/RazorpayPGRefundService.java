package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGPaymentDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGRefundService;

/**
 * Razorpay implementation of PGRefundService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayPGRefundService implements PGRefundService {

    private final RazorpayHelper razorpayHelper;

    @Override
    public PGRefund createRefund(Long facilityId, String paymentId, CreatePGRefundReq req) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            JSONObject refundRequest = new JSONObject();
            if (req != null) {
                if (req.getAmount() != null) {
                    refundRequest.put("amount", razorpayHelper.toPaise(req.getAmount()));
                }
                if (req.getReceipt() != null) {
                    refundRequest.put("receipt", req.getReceipt());
                }
                Map<String, String> notes = req.getNotes();
                if (!CollectionUtils.isEmpty(notes)) {
                    refundRequest.put("notes", new JSONObject(notes));
                }
            }

            // Razorpay API: POST /payments/:id/refund
            Refund refund = razorpayClient.payments.refund(paymentId, refundRequest);

            RazorpayRefund rzpRefund = razorpayHelper.toRazorpayRefund(refund);
            return razorpayHelper.toPGRefund(rzpRefund);

        } catch (RazorpayException rpe) {
            log.error("Error creating refund - facilityId: {}, paymentId: {}", facilityId, paymentId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to create refund");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    @Override
    public PGRefund getRefundById(Long facilityId, String refundId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Razorpay API: GET /refunds/:id
            Refund refund = razorpayClient.refunds.fetch(refundId);

            RazorpayRefund rzpRefund = razorpayHelper.toRazorpayRefund(refund);
            return razorpayHelper.toPGRefund(rzpRefund);

        } catch (RazorpayException rpe) {
            log.error("Error fetching refund - facilityId: {}, refundId: {}", facilityId, refundId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch refund");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("refundId", refundId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    @Override
    public List<PGRefund> getRefundsForPayment(Long facilityId, String paymentId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Razorpay API: GET /payments/:id/refunds
            List<Refund> refunds = razorpayClient.payments.fetchAllRefunds(paymentId);

            return mapRefundsToDomain(refunds);

        } catch (RazorpayException rpe) {
            log.error("Error fetching refunds for payment - facilityId: {}, paymentId: {}", facilityId, paymentId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch refunds for payment");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    @Override
    public PGPaymentDetails getPaymentDetails(Long facilityId, String paymentId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);

            // Fetch payment
            com.razorpay.Payment payment = razorpayClient.payments.fetch(paymentId);
            RazorpayPayment rzpPayment = razorpayHelper.toRazorpayPayment(payment);
            
            // Get orderId from payment for mapping
            String orderId = payment.get("order_id") != null ? payment.get("order_id").toString() : null;
            PGPayment pgPayment = razorpayHelper.toPGPayment(rzpPayment, orderId);

            // Fetch refunds for payment
            List<Refund> refunds = razorpayClient.payments.fetchAllRefunds(paymentId);
            List<PGRefund> pgRefunds = mapRefundsToDomain(refunds);

            return PGPaymentDetails.builder()
                    .payment(pgPayment)
                    .refunds(pgRefunds)
                    .build();

        } catch (RazorpayException rpe) {
            log.error("Error fetching payment details - facilityId: {}, paymentId: {}", facilityId, paymentId, rpe);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch payment details");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.setCause(rpe);
            throw ex;
        }
    }

    // #region Private Helpers

    private List<PGRefund> mapRefundsToDomain(List<Refund> refunds) {
        List<PGRefund> pgRefunds = new ArrayList<>();
        if (refunds != null) {
            for (Refund refund : refunds) {
                RazorpayRefund rzpRefund = razorpayHelper.toRazorpayRefund(refund);
                pgRefunds.add(razorpayHelper.toPGRefund(rzpRefund));
            }
        }
        return pgRefunds;
    }

    // #endregion
}
