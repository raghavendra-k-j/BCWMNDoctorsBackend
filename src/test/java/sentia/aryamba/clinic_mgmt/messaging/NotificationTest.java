package sentia.aryamba.clinic_mgmt.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptRescheduledPatientDto;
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

    /**
     * Test: Appointment Created Event Notification
     * Scenario: Paid appointment is created, payment is pending.
     * This tests the notification sent when a new appointment is booked with payment required.
     */
    @Test
    void sendAppointmentCreatedEvent_Paid() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        dto.setPatientFullName("Ms. Priya Patel");
        dto.setDoctorFullName("Dr. Anil Kumar");

        // Appointment timing
        dto.setApptDate("25 Mar, 2026");
        dto.setApptTime("10:00 AM");

        // Payment pending details for created appointment
        dto.setIsFreeAppointment(false);
        dto.setTotalAmountDisplay("₹500.00");
        dto.setHoldExpiresMinutes(30);
        dto.setHoldExpiresDateTime("25 Mar, 2026 10:30 AM");
        dto.setPaymentLink("https://example.com/pay/order123");
        dto.setPatientApptLink("https://example.com/appt/apt456");

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CREATED_PATIENT, recipient, dto);
    }

    /**
     * Test: Appointment Confirmed Event Notification (Paid)
     * Scenario: Paid appointment is confirmed after successful payment.
     * This tests the notification sent when appointment status changes to CONFIRMED with payment details.
     */
    @Test
    void sendAppointmentConfirmedEvent_Paid() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        dto.setPatientFullName("Mr. Suresh Reddy");
        dto.setDoctorFullName("Dr. Kavitha Sharma");

        // Appointment timing
        dto.setApptDate("28 Mar, 2026");
        dto.setApptTime("02:30 PM");

        // Confirmed appointment links
        dto.setPatientApptLink("https://example.com/appt/confirmed789");
        dto.setPatientJoinMeetingLink("https://meet.example.com/session789");
        dto.setPatientReportsLink("https://example.com/upload/reports789");

        // Confirmed paid appointment details
        dto.setIsFreeAppointment(false);
        dto.setTotalAmountDisplay("₹800.00");
        dto.setPaymentTransactionId("TXN123456789");

        // Send APPT_CONFIRMED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CONFIRMED_PATIENT, recipient, dto);
    }

    /**
     * Test: Appointment Confirmed Event Notification (Free)
     * Scenario: Free appointment is confirmed immediately upon creation (no payment required).
     * This tests the notification sent when a free appointment status is CONFIRMED.
     */
    @Test
    void sendAppointmentConfirmedEvent_Free() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        dto.setPatientFullName("Mrs. Lakshmi Devi");
        dto.setDoctorFullName("Dr. Ramesh Gupta");

        // Appointment timing
        dto.setApptDate("30 Mar, 2026");
        dto.setApptTime("11:00 AM");

        // Confirmed appointment links
        dto.setPatientApptLink("https://example.com/appt/free-confirmed456");
        dto.setPatientJoinMeetingLink("https://meet.example.com/free-session456");
        dto.setPatientReportsLink("https://example.com/upload/free-reports456");

        // Free appointment – no payment fields
        dto.setIsFreeAppointment(true);
        dto.setTotalAmountDisplay(null);
        dto.setPaymentTransactionId(null);

        // Send APPT_CONFIRMED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CONFIRMED_PATIENT, recipient, dto);
    }

    /**
     * Test: Appointment Rescheduled Event Notification
     * Scenario: Appointment is rescheduled to a new time slot.
     * This tests the notification sent when appointment is rescheduled with old and new timing details.
     */
    @Test
    void sendAppointmentRescheduledEvent() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        // Build base appointment DTO with new appointment details
        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        baseDto.setPatientFullName("Mr. Vikram Singh");
        baseDto.setDoctorFullName("Dr. Priya Sharma");

        // New appointment timing
        baseDto.setApptDate("05 Apr, 2026");
        baseDto.setApptTime("03:00 PM");

        // Appointment links
        baseDto.setPatientApptLink("https://example.com/appt/rescheduled123");
        baseDto.setPatientJoinMeetingLink("https://meet.example.com/rescheduled-session123");
        baseDto.setPatientReportsLink("https://example.com/upload/rescheduled-reports123");

        // Build rescheduled DTO
        ApptRescheduledPatientDto rescheduledDto = new ApptRescheduledPatientDto();
        rescheduledDto.setAppt(baseDto);

        // Old appointment timing (before reschedule)
        rescheduledDto.setOldApptDate("01 Apr, 2026");
        rescheduledDto.setOldApptTime("10:00 AM");

        // Reschedule metadata
        rescheduledDto.setRescheduledByUserType("PATIENT");
        rescheduledDto.setRescheduleReason("Patient requested time change due to work schedule conflict");

        // Send APPT_RESCHEDULED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_RESCHEDULED_PATIENT, recipient, rescheduledDto);
    }

}
