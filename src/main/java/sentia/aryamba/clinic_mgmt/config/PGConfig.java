package sentia.aryamba.clinic_mgmt.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
@Getter
@RequiredArgsConstructor
@Slf4j
public class PGConfig {

    @Value("${razorpay.key-id:rzp_test_RfxXxtymEhNaIH}")
    private String keyId;

    @Value("${razorpay.key-secret:VdRFDOWBJYg9PhgNlDEAlPrz}")
    private String keySecret;

    @Value("${razorpay.webhook-secret:}")
    private String webhookSecret;

    @PostConstruct
    public void init() {
        keyId = StringUtils.trimToNull(keyId);
        keySecret = StringUtils.trimToNull(keySecret);
        if (keyId == null || keyId.isEmpty()) {
            log.warn("PGConfig: pg.key-id is not set or empty");
        }
        if (keySecret == null || keySecret.isEmpty()) {
            log.warn("PGConfig: pg.key-secret is not set or empty");
        }
    }

    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        return new RazorpayClient(keyId, keySecret);
    }
}
