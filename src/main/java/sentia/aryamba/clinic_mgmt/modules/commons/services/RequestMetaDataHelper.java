package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.util.Arrays;
import java.util.List;

@Service
public class RequestMetaDataHelper {

    /** Header used to capture the browser or app user-agent string. */
    public static final String UER_AGENT_HEADER = "User-Agent";

    /** Common proxy headers that may carry the original client IP. */
    private static final List<String> IP_HEADERS = Arrays.asList(
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
    );


    /**
     * Extracts request metadata used by account setup, login, and rate limiting.
     */
    public RequestMetadata getRequestMetaData(HttpServletRequest request) {
        String ipAddress = extractIp(request);
        String userAgent = request.getHeader(UER_AGENT_HEADER);
        return new RequestMetadata(ipAddress, userAgent);
    }

    /**
     * Walks the configured proxy header list and falls back to the servlet remote address.
     */
    private String extractIp(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String value = request.getHeader(header);
            if (isValidIp(value)) {
                // Proxies append addresses left-to-right, so the first value is the original client.
                return value.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * Treats blank values and the literal "unknown" as unusable metadata.
     */
    private boolean isValidIp(String ip) {
        return StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip);
    }
}
