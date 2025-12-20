package sentia.aryamba.clinic_mgmt.modules.commons.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Service
@Getter
@RequiredArgsConstructor
public class AppLinkService {

    @Value("${app.webapp-base-url}")
    private String webappBaseUrl;

    public String getMeetingLinkBaseByFacilityId(Long facilityId) {
        return buildUrl(getBaseUrl(facilityId), "meeting");
    }

    public String getApptLinkBaseByFacilityId(Long facilityId) {
        return buildUrl(getBaseUrl(facilityId), "appointments");
    }

    /**
     * Builds payment link for appointment payment.
     * Route: pay/:apptId
     */
    public String getApptPaymentLink(Long facilityId, String apptId) {
        return buildUrl(getBaseUrl(facilityId), "pay-appointment", apptId);
    }

    /**
     * Builds onboarding link for staff/patient setup.
     * Route: auth/setup?token=TOKEN_HERE
     */
    public String getOnboardingLink(Long facilityId, String token) {
        return buildUrl(getBaseUrl(facilityId), "auth/setup") + "?token=" + token;
    }

    public String getBaseUrl(Long facilityId) {
        // TODO: Replace with multi tenant logic
        return normalizeBaseUrl(webappBaseUrl);
    }

    /**
     * Normalizes the base URL by removing trailing slashes
     */
    private String normalizeBaseUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        return url.replaceAll("/+$", "");
    }

    /**
     * Builds a URL by properly joining base URL and path segments
     * Handles leading/trailing slashes in both base and path
     */
    private String buildUrl(String base, String... pathSegments) {
        if (base == null || base.isEmpty()) {
            return base;
        }

        StringBuilder urlBuilder = new StringBuilder(normalizeBaseUrl(base));

        for (String segment : pathSegments) {
            if (segment != null && !segment.isEmpty()) {
                String normalizedSegment = segment.replaceAll("^/+|/+$", "");
                if (!normalizedSegment.isEmpty()) {
                    urlBuilder.append("/").append(normalizedSegment);
                }
            }
        }

        return urlBuilder.toString();
    }
}