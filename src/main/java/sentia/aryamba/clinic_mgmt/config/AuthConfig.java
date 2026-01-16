package sentia.aryamba.clinic_mgmt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.Getter;

/**
 * Configuration for authentication settings including JWT and master password for development.
 */
@Component
@Getter
public class AuthConfig {

    @Value("${auth.jwt.signing-key:wmnhealthcare_secure_jwt_secret_key_2024_change_in_prod}")
    private String jwtSigningKey;

    @Value("${auth.jwt.issuer:wmnhealthcare}")
    private String jwtIssuer;

    @Value("${auth.master-password.enabled:true}")
    private boolean masterPasswordEnabled;

    @Value("${auth.master-password.value:Test@123}")
    private String masterPassword;
}
