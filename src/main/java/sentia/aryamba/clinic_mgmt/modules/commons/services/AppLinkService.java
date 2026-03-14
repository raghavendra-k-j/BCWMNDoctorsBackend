package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.URLUtils;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Validated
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
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/token-login", Map.of("token", token));
    }

    public String getAccountSetupUrl(Long facilityId, String token) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/account-setup", Map.of("token", token));
    }

    public String getAppointmentMeetingUrl(Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/meeting", null);
    }

    public String getAppointmentMeetingUrl(String meetingId, Long participantId, String password) {
        return URLUtils.buildUrl(getBaseUrl(null), "/meeting/" + meetingId, Map.of("participantId", String.valueOf(participantId), "password", password));
    }

    // Deprecated - Use getPatientApptUrl instead
    public String getAppointmentUrl(Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/appointments", null);
    }

    // Deprecated - Use getApptPaymentUrl instead
    public String getAppointmentPaymentUrl(Long facilityId, String apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/pay-appointment/" + apptId, null);
    }

    public String getStaffApptUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/admin/appointments/" + apptId, null);
    }

    public String getPatientApptUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/patient/appointments/" + apptId, null);
    }

    public String getApptPaymentUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/pay/appointments/" + apptId, null);
    }

    public String getApptStaffReportsUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/admin/patient-report-upload/" + apptId, null);
    }

    public String getApptPatientReportsUploadUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/patient/upload-report/" + apptId, null);
    }

    public String getApptPatientNewApptUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/patient/new-appointment/" + apptId, null);
    }

    public String getApptStaffNewApptUrl(Long facilityId, Long apptId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/admin/new-appointment/" + apptId, null);
    }

    /**
     * Returns the staff login URL for the given facility.
     */
    public String getStaffLoginUrl(@NotNull Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/admin-login", null);
    }

    /**
     * Returns the patient login URL for the given facility.
     */
    public String getPatientLoginUrl(@NotNull Long facilityId) {
        return URLUtils.buildUrl(getBaseUrl(facilityId), "/patient-login", null);
    }

}