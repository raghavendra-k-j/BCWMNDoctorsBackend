package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGRefundService;

import java.util.List;

/**
 * Razorpay implementation of PGRefundService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class RazorpayPGRefundService implements PGRefundService {

    private final AppAmtUtils appAmtUtils;
    private final RazorpayHelper razorpayHelper;
    private final RazorpayDtoHelper razorpayDtoHelper;

    /**
     * Creates a refund for a payment at Razorpay.
     */
    @Override
    public PGRefund createRefund(@NotNull Long facilityId, @Valid @NotNull CreatePGRefundReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
        String paymentId = req.getPgPaymentId();

        try {
            // Building refund request payload
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", appAmtUtils.amountMajorToMinor(req.getAmount()));
            refundRequest.put("receipt", req.getReceipt());
            if (!CollectionUtils.isEmpty(req.getNotes())) {
                refundRequest.put("notes", new JSONObject(req.getNotes()));
            }

            // Creating refund via Razorpay API
            Refund refund = razorpayClient.payments.refund(paymentId, refundRequest);
            return razorpayDtoHelper.pgRefundFromRazorpayRefund(razorpayDtoHelper.razorpayRefundFromEntity(refund));

        } catch (RazorpayException e) {
            log.error("Razorpay refund creation failed - facilityId: {}, paymentId: {}", facilityId, paymentId, e);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to create Razorpay refund");
            ex.setErrorCode(PaymentGatewayException.PG_REFUND_CREATE_FAILED);
            ex.setTitle("Refund processing error");
            ex.setDetail("Unable to process refund. Please try again.");
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.addDataItem("amount", req.getAmount());
            ex.setSeverity(Severity.CRITICAL);
            ex.setCause(e);
            throw ex;
        }
    }

    /**
     * Retrieves the details of a specific refund from Razorpay.
     */
    @Override
    public PGRefund getRefundById(@NotNull Long facilityId, @NotBlank String refundId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
            Refund refund = razorpayClient.refunds.fetch(refundId);
            return razorpayDtoHelper.pgRefundFromRazorpayRefund(razorpayDtoHelper.razorpayRefundFromEntity(refund));
        } catch (RazorpayException e) {
            log.error("Error fetching refund from Razorpay - facilityId: {}, refundId: {}", facilityId, refundId, e);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch refund from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("refundId", refundId);
            ex.setCause(e);
            throw ex;
        }
    }

    /**
     * Fetches all refunds associated with a payment from Razorpay.
     */
    @Override
    public List<PGRefund> getRefundsForPayment(@NotNull Long facilityId, @NotBlank String paymentId) {
        try {
            RazorpayClient razorpayClient = razorpayHelper.createClientOrThrow(facilityId);
            List<Refund> refunds = razorpayClient.payments.fetchAllRefunds(paymentId);
            return razorpayDtoHelper.pgRefundListFromRazorpayEntityList(refunds);
        } catch (RazorpayException e) {
            log.error("Error fetching refunds for payment from Razorpay - facilityId: {}, paymentId: {}", facilityId, paymentId, e);
            PaymentGatewayException ex = new PaymentGatewayException("Failed to fetch refunds for payment from Razorpay");
            ex.setSeverity(Severity.CRITICAL);
            ex.addDataItem("facilityId", facilityId);
            ex.addDataItem("paymentId", paymentId);
            ex.setCause(e);
            throw ex;
        }
    }

}
