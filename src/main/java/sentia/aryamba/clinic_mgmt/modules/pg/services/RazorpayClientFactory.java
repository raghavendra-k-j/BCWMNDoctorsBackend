package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.pg.exceptions.PaymentGatewayException;

/**
 * Factory for creating facility-specific RazorpayClient instances.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayClientFactory {

    private final PGConfigHelper pgConfigHelper;

    /**
     * Creates a RazorpayClient for a specific facility
     */
    public RazorpayClient createClient(Long facilityId) throws RazorpayException {
        String keyId = pgConfigHelper.getPgKey(facilityId);
        String keySecret = pgConfigHelper.getPgSecret(facilityId);
        return new RazorpayClient(keyId, keySecret);
    }

    public RazorpayClient createClientOrThrow(Long facilityId) {
        try {
            return createClient(facilityId);
        } catch (RazorpayException e) {
            log.error("Error creating Razorpay client for facilityId {}: {}", facilityId, e.getMessage());
            var error = new PaymentGatewayException("Failed to create Razorpay client");
            error.setSeverity(Severity.CRITICAL);
            error.addDataItem("facilityId", facilityId);
            error.setCause(e);
            throw error;
        }
    }


}
