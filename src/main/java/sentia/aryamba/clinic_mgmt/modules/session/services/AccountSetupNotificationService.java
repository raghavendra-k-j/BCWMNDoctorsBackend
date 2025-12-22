package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailTemplateContent;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailTemplateHelper;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsTemplateHelper;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppTemplateHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccountSetupNotificationService {

    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;
    private final IdentityAccessConfigHelper configHelper;
    private final EmailTemplateHelper emailTemplateHelper;
    private final SmsTemplateHelper smsTemplateHelper;
    private final WhatsAppTemplateHelper whatsAppTemplateHelper;

    private static final String STAFF_EMAIL_TEMPLATE = "staff-account-setup.html";
    private static final String PATIENT_EMAIL_TEMPLATE = "patient-account-setup.html";
    private static final String STAFF_SMS_TEMPLATE = "staff-account-setup.txt";
    private static final String PATIENT_SMS_TEMPLATE = "patient-account-setup.txt";
    private static final String STAFF_WHATSAPP_TEMPLATE = "staff-account-setup.txt";
    private static final String PATIENT_WHATSAPP_TEMPLATE = "patient-account-setup.txt";

    //#region Public API

    public void sendStaffOnboardingNotification(Long facilityId, String email, String phone, Map<String, Object> context) {
        List<Channels> channels = configHelper.getStaffAccountSetupDeliveryChannels(facilityId);

        for (Channels channel : channels) {
            switch (channel) {
                case EMAIL -> {
                    if (StringUtils.isNotBlank(email)) {
                        sendStaffEmail(email, context);
                    }
                }
                case SMS -> {
                    if (StringUtils.isNotBlank(phone)) {
                        sendStaffSms(phone, context);
                    }
                }
                case WHATSAPP -> {
                    if (StringUtils.isNotBlank(phone)) {
                        sendStaffWhatsApp(phone, context);
                    }
                }
            }
        }
    }

    public void sendPatientOnboardingNotification(Long facilityId, String email, String phone, String whatsappNo, Map<String, Object> context) {
        List<Channels> channels = configHelper.getPatientAccountSetupDeliveryChannels(facilityId);

        for (Channels channel : channels) {
            switch (channel) {
                case EMAIL -> {
                    if (StringUtils.isNotBlank(email)) {
                        sendPatientEmail(email, context);
                    }
                }
                case SMS -> {
                    if (StringUtils.isNotBlank(phone)) {
                        sendPatientSms(phone, context);
                    }
                }
                case WHATSAPP -> {
                    String targetPhone = StringUtils.isNotBlank(whatsappNo) ? whatsappNo : phone;
                    if (StringUtils.isNotBlank(targetPhone)) {
                        sendPatientWhatsApp(targetPhone, context);
                    }
                }
            }
        }
    }

    //#endregion

    //#region Staff Notifications

    private void sendStaffEmail(String toEmail, Map<String, Object> context) {
        EmailTemplateContent content = emailTemplateHelper.loadAndRender(STAFF_EMAIL_TEMPLATE, context);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(toEmail);
        req.setSubject(content.getSubject());
        req.setBody(content.getBody());
        req.setType(EmailType.HTML);

        emailSender.sendEmail(req);
    }

    private void sendStaffSms(String toPhone, Map<String, Object> context) {
        String message = smsTemplateHelper.loadAndRender(STAFF_SMS_TEMPLATE, context);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        smsSender.sendSms(req);
    }

    private void sendStaffWhatsApp(String toPhone, Map<String, Object> context) {
        String message = whatsAppTemplateHelper.loadAndRender(STAFF_WHATSAPP_TEMPLATE, context);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        whatsAppSender.sendWhatsApp(req);
    }

    //#endregion

    //#region Patient Notifications

    private void sendPatientEmail(String toEmail, Map<String, Object> context) {
        EmailTemplateContent content = emailTemplateHelper.loadAndRender(PATIENT_EMAIL_TEMPLATE, context);

        EmailSenderReq req = new EmailSenderReq();
        req.setTo(toEmail);
        req.setSubject(content.getSubject());
        req.setBody(content.getBody());
        req.setType(EmailType.HTML);

        emailSender.sendEmail(req);
    }

    private void sendPatientSms(String toPhone, Map<String, Object> context) {
        String message = smsTemplateHelper.loadAndRender(PATIENT_SMS_TEMPLATE, context);

        SmsSenderReq req = new SmsSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        smsSender.sendSms(req);
    }

    private void sendPatientWhatsApp(String toPhone, Map<String, Object> context) {
        String message = whatsAppTemplateHelper.loadAndRender(PATIENT_WHATSAPP_TEMPLATE, context);

        WhatsAppSenderReq req = new WhatsAppSenderReq();
        req.setTo(toPhone);
        req.setMessage(message);

        whatsAppSender.sendWhatsApp(req);
    }

    //#endregion
}
