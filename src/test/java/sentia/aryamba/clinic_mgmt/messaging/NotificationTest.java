package sentia.aryamba.clinic_mgmt.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedPatientDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedStaffDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.EmailVerificationDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "file:properties/application.properties")
public class NotificationTest {

    public static final Long TESTING_FACILITY_ID = 1001L;

    @Autowired
    private FacilityRepo facilityRepo;

    @Autowired
    private NotificationSender notificationSender;

    @Autowired
    private NotificationDtoHelper notificationDtoHelper;

    @Autowired
    private AppLinkService appLinkService;

    @Test
    void sendAccountCreatedNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        AccountCreatedPatientDto patientDto = new AccountCreatedPatientDto();
        patientDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        patientDto.setPatientId("WMN12345");
        patientDto.setPatientFullName("Sanjana Sharma");
        patientDto.setLoginLink(appLinkService.getTokenLoginUrl(TESTING_FACILITY_ID, "abcd-efgh-ijkl-mnop"));
        notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID);
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_CREATED_PATIENT, recipient, patientDto);
    }

    @Test
    void sendAccountCreatedStaffNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        AccountCreatedStaffDto staffDto = new AccountCreatedStaffDto();
        staffDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        staffDto.setStaffFullName("Dr. Rahul Sharma");
        staffDto.setLoginLink(appLinkService.getTokenLoginUrl(TESTING_FACILITY_ID, "stuv-wxyz-abcd-efgh"));
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_CREATED_STAFF, recipient, staffDto);
    }

    @Test
    void sendEmailVerificationNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        EmailVerificationDto dto = new EmailVerificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        dto.setFullName("John Doe");
        dto.setVerificationCode("847291");
        dto.setExpiresInMinutes(15);
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_SETUP_EMAIL_VERIFICATION, recipient, dto);
    }


    @Test
    void sendPaymentPendingNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");

        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        dto.setPatientFullName("Ms. Sanjana Sharma");
        dto.setDoctorFullName("Dr. Rahul Sharma");
        dto.setApptDate("15 Mar, 2026");
        dto.setApptTime("11:30 AM");
        dto.setTotalAmountDisplay("₹750.00");
        dto.setHoldExpiresMinutes(30);
        dto.setHoldExpiresDateTime("15 Mar, 2026 12:00 PM");
        dto.setPaymentLink("https://example.com/pay/abc123");
        dto.setPatientApptLink("https://example.com/appt/xyz789");
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CREATED_PATIENT, recipient, dto);
    }


    @Test
    void sendAppointmentConfirmed_Paid() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");

        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Common fields
        dto.setPatientFullName("Ms. Sanjana Sharma");
        dto.setDoctorFullName("Dr. Rahul Sharma");
        dto.setApptDate("20 Mar, 2026");
        dto.setApptTime("09:45 AM");
        dto.setPatientApptLink("https://example.com/appt/xyz789");
        dto.setPatientJoinMeetingLink("https://meet.example.com/abc123");
        dto.setPatientReportsLink("https://example.com/upload/xyz789");

        // Paid appointment details
        dto.setIsFreeAppointment(false);
        dto.setTotalAmountDisplay("₹1,250.00");
        dto.setPaymentTransactionId("TXN987654321");

        notificationSender.sendNotification(
                MessageTemplateKeys.APPT_CONFIRMED_PATIENT,
                recipient,
                dto
        );
    }

    @Test
    void sendAppointmentConfirmed_Free() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");

        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Common fields
        dto.setPatientFullName("Mr. Amit Kumar");
        dto.setDoctorFullName("Dr. Priya Singh");
        dto.setApptDate("22 Mar, 2026");
        dto.setApptTime("03:15 PM");
        dto.setPatientApptLink("https://example.com/appt/abc456");
        dto.setPatientJoinMeetingLink("https://meet.example.com/def456");
        dto.setPatientReportsLink("https://example.com/upload/abc456");

        // Free appointment – no payment fields
        dto.setIsFreeAppointment(true);
        dto.setTotalAmountDisplay(null);
        dto.setPaymentTransactionId(null);

        notificationSender.sendNotification(
                MessageTemplateKeys.APPT_CONFIRMED_PATIENT,
                recipient,
                dto
        );
    }

}
