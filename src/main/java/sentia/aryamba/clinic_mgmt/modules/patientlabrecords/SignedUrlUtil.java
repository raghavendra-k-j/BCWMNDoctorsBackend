package sentia.aryamba.clinic_mgmt.modules.patientlabrecords;

import org.apache.commons.codec.digest.DigestUtils;

public class SignedUrlUtil {

    private static final String SECRET_KEY = "Secret@123";

    public static String generate(String filePath, int validSeconds) {

        long expiry = (System.currentTimeMillis() / 1000) + validSeconds;
        String data = filePath + expiry + SECRET_KEY;
        String sig = DigestUtils.sha256Hex(data);

        return "http://localhost:8080" +
                filePath +
                "?exp=" + expiry +
                "&sig=" + sig;
    }
}

