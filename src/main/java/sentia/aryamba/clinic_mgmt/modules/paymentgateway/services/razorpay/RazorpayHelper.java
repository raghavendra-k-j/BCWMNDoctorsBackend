package sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.razorpay;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.core.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgConfigHelper;

/**
 * Helper for Razorpay operations.
 * Provides client factory methods.
 * Code Review: COMPLETED
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class RazorpayHelper {

    private final PgConfigHelper pgConfigHelper;


    //#region Client Factory

    /**
     * Creates a new RazorpayClient instance configured with facility-specific keys.
     * Code Review: COMPLETED
     * TODO: Including versioning in the api key/secret retrieval for future-proofing.
     */
    public RazorpayClient createClient(@NotNull Long facilityId) throws RazorpayException {
        String keyId = pgConfigHelper.getRazorpayKey(facilityId);
        String keySecret = pgConfigHelper.getRazorpaySecret(facilityId);
        return new RazorpayClient(keyId, keySecret);
    }

    /**
     * Creates a RazorpayClient, wrapping any checked exceptions into a runtime PaymentGatewayException.
     * Code Review: COMPLETED
     */
    public RazorpayClient createClientOrThrow(@NotNull Long facilityId) {
        try {
            return createClient(facilityId);
        } catch (RazorpayException e) {
            log.error("Error creating Razorpay client for facilityId {}: {}", facilityId, e.getMessage());
            PaymentGatewayException error = new PaymentGatewayException("Failed to create Razorpay client");
            error.setErrorCode(PaymentGatewayException.PG_CLIENT_INIT_FAILED);
            error.setSeverity(Severity.CRITICAL);
            error.addDataItem("facilityId", facilityId);
            error.setCause(e);
            throw error;
        }
    }
    //#endregion
}
