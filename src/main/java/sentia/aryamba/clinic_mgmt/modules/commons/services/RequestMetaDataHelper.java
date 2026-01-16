package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.util.Arrays;
import java.util.List;

@Service
public class RequestMetaDataHelper {

    public static final String UER_AGENT_HEADER = "User-Agent";

    // Common headers used by proxies to pass the original client IP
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
     * @return RequestMetadata containing client's IP and User-Agent
     */
    public RequestMetadata getRequestMetaData(HttpServletRequest request) {
        String ipAddress = extractIp(request);
        String userAgent = request.getHeader(UER_AGENT_HEADER);
        return new RequestMetadata(ipAddress, userAgent);
    }

    /**
     * @return the client's IP address by checking various headers.
     */
    private String extractIp(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String value = request.getHeader(header);
            if (isValidIp(value)) {
                // In case of multiple IPs, first one is the client's real IP
                return value.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * @return true if the IP is non-empty and not "unknown"
     */
    private boolean isValidIp(String ip) {
        return StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip);
    }
}