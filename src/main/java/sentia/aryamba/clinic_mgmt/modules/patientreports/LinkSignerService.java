package sentia.aryamba.clinic_mgmt.modules.patientreports;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class LinkSignerService {

    private final String SECRET_KEY = "your-very-secure-secret-key"; // Keep this private

    public String generateSignedUrl(String filename) {
        long expiry = System.currentTimeMillis() + (60 * 60 * 1000); // 1 hour from now
        String dataToSign = filename + ":" + expiry;

        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(SECRET_KEY.getBytes(), "HmacSHA256");
            sha256_HMAC.init(secret_key);

            String hash = Base64.getUrlEncoder().encodeToString(sha256_HMAC.doFinal(dataToSign.getBytes()));

            // Return a URL that includes the filename, expiry, and the signature
            return "/api/files/stream/" + filename + "?expires=" + expiry + "&signature=" + hash;
        } catch (Exception e) {
            throw new RuntimeException("Could not sign link");
        }
    }
}