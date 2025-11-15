package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class PgConfig {

    @Value("${pg.razorpay.key-id:rzp_test_RfxXxtymEhNaIH}")
    private String razorpayKeyId;

    @Value("${pg.razorpay.key-secret:VdRFDOWBJYg9PhgNlDEAlPrz}")
    private String razorpayKeySecret;
}