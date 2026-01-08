package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Factory for creating facility-specific RazorpayClient instances.
 */
@Service
@RequiredArgsConstructor
public class RazorpayClientFactory {

    private final PGConfigHelper pgConfigHelper;

    /** Creates a RazorpayClient for a specific facility */
    public RazorpayClient createClient(Long facilityId) throws RazorpayException {
        String keyId = pgConfigHelper.getPgKey(facilityId);
        String keySecret = pgConfigHelper.getPgSecret(facilityId);
        return new RazorpayClient(keyId, keySecret);
    }
}
