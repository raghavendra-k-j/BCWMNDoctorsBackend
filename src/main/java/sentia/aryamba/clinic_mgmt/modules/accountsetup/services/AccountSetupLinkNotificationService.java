package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.constants.IdentityAccessKeys;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.List;

/**
 * Reusable service for sending account setup link notifications.
 * <p>
 * Used by:
 * - StaffUpsertService / PatientUpsertService for initial notification
 * - AccountSetupResendService for admin-triggered resend
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupLinkNotificationService {

    private final AccountSetupNotificationService notificationService;
    private final IdentityAccessConfigHelper configurationHelper;
    private final AppLinkService appLinkService;

    /**
     * Send account setup link notification to staff via default channels.
     */
    public void sendToStaff(StaffEntity staff, AccountSetupEntity accountSetup) {
        validateAccountSetupNotCompleted(staff.getAccountSetupCompleted(), "staff");
        Long facilityId = staff.getFacilityId();
        List<Channels> channels = configurationHelper.getStaffAccountSetupDefaultChannels(facilityId);
        sendToStaff(staff, accountSetup, channels);
    }

    /**
     * Send account setup link notification to staff via specified channels.
     */
    public void sendToStaff(StaffEntity staff, AccountSetupEntity accountSetup, List<Channels> channels) {
        validateAccountSetupNotCompleted(staff.getAccountSetupCompleted(), "staff");
        Long facilityId = staff.getFacilityId();

        for (Channels channel : channels) {
            switch (channel) {
                case EMAIL -> {
                    if (StringUtils.isNotBlank(staff.getEmail())) {
                        Context emailContext = buildStaffEmailContext(facilityId, staff, accountSetup);
                        notificationService.sendEmail(
                                facilityId,
                                staff.getEmail(),
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_STAFF_EMAIL_TEMPLATE,
                                emailContext
                        );
                    }
                }
                case SMS -> {
                    if (StringUtils.isNotBlank(staff.getPhone())) {
                        Context smsContext = buildStaffSmsContext(facilityId, staff, accountSetup);
                        notificationService.sendSms(
                                facilityId,
                                staff.getPhone(),
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_STAFF_SMS_TEMPLATE,
                                smsContext
                        );
                    }
                }
                case WHATSAPP -> {
                    if (StringUtils.isNotBlank(staff.getPhone())) {
                        Context whatsappContext = buildStaffWhatsAppContext(facilityId, staff, accountSetup);
                        notificationService.sendWhatsApp(
                                facilityId,
                                staff.getPhone(),
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_STAFF_WHATSAPP_TEMPLATE,
                                whatsappContext
                        );
                    }
                }
            }
        }
    }

    /**
     * Send account setup link notification to patient via default channels.
     */
    public void sendToPatient(PatientEntity patient, AccountSetupEntity accountSetup) {
        validateAccountSetupNotCompleted(patient.getAccountSetupCompleted(), "patient");
        Long facilityId = patient.getFacilityId();
        List<Channels> channels = configurationHelper.getPatientAccountSetupDefaultChannels(facilityId);
        sendToPatient(patient, accountSetup, channels);
    }

    /**
     * Send account setup link notification to patient via specified channels.
     */
    public void sendToPatient(PatientEntity patient, AccountSetupEntity accountSetup, List<Channels> channels) {
        validateAccountSetupNotCompleted(patient.getAccountSetupCompleted(), "patient");
        Long facilityId = patient.getFacilityId();

        for (Channels channel : channels) {
            switch (channel) {
                case EMAIL -> {
                    if (StringUtils.isNotBlank(patient.getEmail())) {
                        Context emailContext = buildPatientEmailContext(facilityId, patient, accountSetup);
                        notificationService.sendEmail(
                                facilityId,
                                patient.getEmail(),
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_PATIENT_EMAIL_TEMPLATE,
                                emailContext
                        );
                    }
                }
                case SMS -> {
                    if (StringUtils.isNotBlank(patient.getPhone())) {
                        Context smsContext = buildPatientSmsContext(facilityId, patient, accountSetup);
                        notificationService.sendSms(
                                facilityId,
                                patient.getPhone(),
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_PATIENT_SMS_TEMPLATE,
                                smsContext
                        );
                    }
                }
                case WHATSAPP -> {
                    String targetPhone = patient.getResolvedWhatsappNo();
                    if (StringUtils.isNotBlank(targetPhone)) {
                        Context whatsappContext = buildPatientWhatsAppContext(facilityId, patient, accountSetup);
                        notificationService.sendWhatsApp(
                                facilityId,
                                targetPhone,
                                IdentityAccessKeys.KEY_ACCOUNT_SETUP_PATIENT_WHATSAPP_TEMPLATE,
                                whatsappContext
                        );
                    }
                }
            }
        }
    }

    // Validation

    private void validateAccountSetupNotCompleted(Boolean accountSetupCompleted, String userType) {
        if (Boolean.TRUE.equals(accountSetupCompleted)) {
            throw new HttpException(HttpStatus.BAD_REQUEST,
                    "Account setup already completed for this " + userType);
        }
    }

    // Staff Context Builders

    private Context buildStaffBaseContext(Long facilityId, StaffEntity staff, AccountSetupEntity accountSetup) {
        Context context = new Context();
        context.setVariable("staffName", staff.getFullName());
        context.setVariable("accountSetupLink", appLinkService.getAccountSetupUrl(facilityId, accountSetup.getToken()));
        context.setVariable("expiresAt", accountSetup.getExpiresAt());
        return context;
    }

    private Context buildStaffEmailContext(Long facilityId, StaffEntity staff, AccountSetupEntity accountSetup) {
        Context context = buildStaffBaseContext(facilityId, staff, accountSetup);
        context.setVariable("email", staff.getEmail());
        return context;
    }

    private Context buildStaffSmsContext(Long facilityId, StaffEntity staff, AccountSetupEntity accountSetup) {
        return buildStaffBaseContext(facilityId, staff, accountSetup);
    }

    private Context buildStaffWhatsAppContext(Long facilityId, StaffEntity staff, AccountSetupEntity accountSetup) {
        return buildStaffBaseContext(facilityId, staff, accountSetup);
    }

    // Patient Context Builders

    private Context buildPatientBaseContext(Long facilityId, PatientEntity patient, AccountSetupEntity accountSetup) {
        Context context = new Context();
        context.setVariable("patientName", patient.getName());
        context.setVariable("accountSetupLink", appLinkService.getAccountSetupUrl(facilityId, accountSetup.getToken()));
        context.setVariable("expiresAt", accountSetup.getExpiresAt());
        return context;
    }

    private Context buildPatientEmailContext(Long facilityId, PatientEntity patient, AccountSetupEntity accountSetup) {
        Context context = buildPatientBaseContext(facilityId, patient, accountSetup);
        context.setVariable("email", patient.getEmail());
        return context;
    }

    private Context buildPatientSmsContext(Long facilityId, PatientEntity patient, AccountSetupEntity accountSetup) {
        return buildPatientBaseContext(facilityId, patient, accountSetup);
    }

    private Context buildPatientWhatsAppContext(Long facilityId, PatientEntity patient, AccountSetupEntity accountSetup) {
        return buildPatientBaseContext(facilityId, patient, accountSetup);
    }
}
