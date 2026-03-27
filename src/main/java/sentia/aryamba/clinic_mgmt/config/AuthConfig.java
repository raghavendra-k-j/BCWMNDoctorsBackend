package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Configuration for authentication settings including JWT and master password for development.
 */
@Component
@Getter
public class AuthConfig {

    @Value("${auth.jwt.signing-key:wmndoctors_secure_jwt_secret_key_2026_change_in_prod}")
    private String jwtSigningKey;

    @Value("${auth.jwt.issuer:wmndoctors}")
    private String jwtIssuer;

    @Value("${auth.master-password.enabled:true}")
    private boolean masterPasswordEnabled;

    @Value("${auth.master-password.value:Test@123}")
    private String masterPassword;

    @Value("${auth.test-otp.enabled:true}")
    private boolean testOtpEnabled;

    @Value("${auth.test-otp.value:654321}")
    private String testOtp;

}
