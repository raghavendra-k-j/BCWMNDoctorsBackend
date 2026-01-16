package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.HexFormat;


@Service
public class SignedUrlService {

    @Value("${signed-url.base-url}")
    private String baseUrl; // http://localhost

    @Value("${signed-url.secret}")
    private String secret;

    @Value("${signed-url.expiry-seconds}")
    private long expirySeconds;

    public String generateUrl(String relativePath) {

        long expiry = Instant.now()
                .plusSeconds(expirySeconds)
                .getEpochSecond();

        String data = relativePath + ":" + expiry;
        String signature = hmacSha256(data, secret);

        return baseUrl + relativePath +
                "?exp=" + expiry +
                "&sig=" + signature;
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


/*
@Service
public class SignedUrlService {

    @Value("${signed-url.base-url}")
    private String baseUrl;

    @Value("${signed-url.secret}")
    private String secret;

    @Value("${signed-url.expiry-seconds}")
    private long expirySeconds;

    public String generateUrl(String relativePath) {

        long expiry = Instant.now()
                .plusSeconds(expirySeconds)
                .getEpochSecond();

        String data = relativePath + ":" + expiry;
        String signature = hmacSha256(data, secret);

        return baseUrl + relativePath +
                "?exp=" + expiry +
                "&sig=" + signature;
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign URL", e);
        }
    }
}
*/

/*@Service
public class SignedUrlService {

    private static final String BASE_URL = "http://localhost/Sentiacare/";
    private static final String SECRET = "CHANGE_THIS_SECRET";
    private static final int EXPIRY_SECONDS = 600; // 5 minutes

    public String generateUrl(String relativePath) {

        long expiry = Instant.now().plusSeconds(EXPIRY_SECONDS).getEpochSecond();

        String data = relativePath + ":" + expiry;
        String signature = hmacSha256(data, SECRET);

        return BASE_URL + relativePath +
                "?exp=" + expiry +
                "&sig=" + signature;
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            mac.init(key);
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to sign URL", e);
        }
    }
}*/
