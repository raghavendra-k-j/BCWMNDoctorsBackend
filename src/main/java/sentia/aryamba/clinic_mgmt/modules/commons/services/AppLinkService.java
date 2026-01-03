package sentia.aryamba.clinic_mgmt.modules.commons.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.utils.URLUtils;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AppLinkService {

    @Value("${app.webapp-base-url}")
    private String webappBaseUrl;

    public String getBaseUrl(Long facilityId) {
        // TODO: Replace with multi-tenant logic
        return URLUtils.normalizeBaseUrl(webappBaseUrl);
    }

    public String getConsentDocumentUrl(Long facilityId, UserType userType) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/consent-document", Map.of("user-type", userType.getValue().toLowerCase()));
    }

    public String getTokenLoginUrl(Long facilityId, String token) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/auth/token", Map.of("token", token));
    }

    public String getAccountSetupUrl(Long facilityId, String token) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/account-setup", Map.of("token", token));
    }

    public String getAppointmentMeetingUrl(Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/meeting", null);
    }

    public String getAppointmentUrl(Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/appointments", null);
    }

    public String getAppointmentPaymentUrl(Long facilityId, String apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/pay-appointment/" + apptId, null);
    }
}
