package sentia.aryamba.clinic_mgmt.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptCancelledPatientDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptExpiredPatientDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptRescheduledPatientDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedPatientDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedStaffDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.EmailVerificationDto;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.notification.models.ForgotPasswordEmailDto;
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
     * Test: Forgot Password Email OTP Notification
     * Scenario: User requests password reset via email.
     * This tests the notification sent when a user initiates forgot password flow with email channel.
     */
    @Test
    void sendForgotPasswordEmailNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        ForgotPasswordEmailDto dto = new ForgotPasswordEmailDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        dto.setFullName("Mr Rajesh Kumar");
        dto.setVerificationCode("592847");
        dto.setExpiresInMinutes(10);
        notificationSender.sendNotification(MessageTemplateKeys.FORGOT_PASSWORD_EMAIL_OTP, recipient, dto);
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

    /**
     * Test: Appointment Cancelled Event Notification
     * Scenario: Appointment is cancelled by the patient.
     * This tests the notification sent when appointment is cancelled with reason and refund details.
     */
    @Test
    void sendAppointmentCancelledEvent() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        // Build base appointment DTO
        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        baseDto.setPatientFullName("Mr. Amit Kumar");
        baseDto.setDoctorFullName("Dr. Sunita Rao");
        baseDto.setDoctorSpecialization("General Physician");

        // Appointment timing
        baseDto.setApptDate("15 Apr, 2026");
        baseDto.setApptTime("04:00 PM");

        // Appointment links
        baseDto.setPatientApptLink("https://example.com/appt/cancelled123");
        baseDto.setPatientNewApptLink("https://example.com/appt/new");

        // Build cancelled DTO
        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);

        // Cancellation metadata
        cancelledDto.setIsAutoCancelled(false);
        cancelledDto.setCancelledByUserType("PATIENT");
        cancelledDto.setCancellationReason("Patient requested cancellation due to emergency");
        cancelledDto.setIsPaymentReceived(true);

        // Send APPT_CANCELLED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Free Appointment Cancelled by Patient
     * Scenario: Patient cancels a free appointment (no payment involved).
     * This tests the notification sent when patient cancels a free appointment without refund.
     */
    @Test
    void sendAppointmentCancelled_Free_ByPatient() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");

        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        baseDto.setPatientFullName("Ms. Kavitha R.");
        baseDto.setDoctorFullName("Dr. Arun Sharma");
        baseDto.setApptDate("20 Mar, 2026");
        baseDto.setApptTime("09:30 AM");
        baseDto.setPatientApptLink("https://example.com/appt/free-cancelled001");
        baseDto.setPatientNewApptLink("https://example.com/appt/book-new");

        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);
        cancelledDto.setIsAutoCancelled(false);
        cancelledDto.setCancelledByUserType("PATIENT");
        cancelledDto.setCancellationReason("Patient not available on the scheduled date");
        cancelledDto.setIsPaymentReceived(false); // Free appointment - no payment

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Paid Appointment Cancelled by Patient
     * Scenario: Patient cancels a paid appointment after payment.
     * This tests the notification sent when patient cancels with refund information.
     */
    @Test
    void sendAppointmentCancelled_Paid_ByPatient() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");

        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        baseDto.setPatientFullName("Mr. Ramesh Kumar");
        baseDto.setDoctorFullName("Dr. Sneha Patel");
        baseDto.setApptDate("22 Mar, 2026");
        baseDto.setApptTime("11:00 AM");
        baseDto.setPatientApptLink("https://example.com/appt/paid-cancelled002");
        baseDto.setPatientNewApptLink("https://example.com/appt/book-new");

        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);
        cancelledDto.setIsAutoCancelled(false);
        cancelledDto.setCancelledByUserType("PATIENT");
        cancelledDto.setCancellationReason("Change in travel plans");
        cancelledDto.setIsPaymentReceived(true); // Paid appointment - refund will be initiated

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Appointment Cancelled by Staff/Hospital
     * Scenario: Hospital staff or admin cancels an appointment.
     * This tests the notification sent when hospital initiates cancellation.
     */
    @Test
    void sendAppointmentCancelled_ByStaff() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");

        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        baseDto.setPatientFullName("Mrs. Padma Devi");
        baseDto.setDoctorFullName("Dr. Vijay Krishna");
        baseDto.setApptDate("25 Mar, 2026");
        baseDto.setApptTime("02:00 PM");
        baseDto.setPatientApptLink("https://example.com/appt/staff-cancelled003");
        baseDto.setPatientNewApptLink("https://example.com/appt/book-new");

        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);
        cancelledDto.setIsAutoCancelled(false);
        cancelledDto.setCancelledByUserType("STAFF"); // Staff initiated cancellation
        cancelledDto.setCancellationReason("Doctor unavailable due to emergency");
        cancelledDto.setIsPaymentReceived(true); // Refund will be initiated

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Appointment Cancelled by Patient (General)
     * Scenario: Patient initiates cancellation with detailed reason.
     * This tests the general patient-initiated cancellation flow.
     */
    @Test
    void sendAppointmentCancelled_ByPatient() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");

        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        baseDto.setPatientFullName("Mr. Srinivas Murthy");
        baseDto.setDoctorFullName("Dr. Lakshmi Prasad");
        baseDto.setApptDate("28 Mar, 2026");
        baseDto.setApptTime("04:30 PM");
        baseDto.setPatientApptLink("https://example.com/appt/patient-cancelled004");
        baseDto.setPatientNewApptLink("https://example.com/appt/book-new");

        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);
        cancelledDto.setIsAutoCancelled(false);
        cancelledDto.setCancelledByUserType("PATIENT");
        cancelledDto.setCancellationReason("Patient recovered, consultation no longer needed");
        cancelledDto.setIsPaymentReceived(true); // Refund will be initiated

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Appointment Auto-Cancelled by System
     * Scenario: System automatically cancels appointment due to payment timeout.
     * This tests the notification sent when appointment is auto-cancelled.
     */
    @Test
    void sendAppointmentCancelled_AutoCancelled() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");

        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        baseDto.setPatientFullName("Ms. Anjali Verma");
        baseDto.setDoctorFullName("Dr. Rajesh Nair");
        baseDto.setApptDate("30 Mar, 2026");
        baseDto.setApptTime("10:00 AM");
        baseDto.setPatientApptLink("https://example.com/appt/auto-cancelled005");
        baseDto.setPatientNewApptLink("https://example.com/appt/book-new");

        ApptCancelledPatientDto cancelledDto = new ApptCancelledPatientDto();
        cancelledDto.setBaseNotificationDto(baseDto);
        cancelledDto.setIsAutoCancelled(true); // System auto-cancelled
        cancelledDto.setCancelledByUserType("SYSTEM"); // System initiated
        cancelledDto.setCancellationReason("Payment not completed within 30 minutes");
        cancelledDto.setIsPaymentReceived(false); // No payment was received

        notificationSender.sendNotification(MessageTemplateKeys.APPT_CANCELLED_PATIENT, recipient, cancelledDto);
    }

    /**
     * Test: Appointment Expired Event Notification (Missed Appointment)
     * Scenario: Confirmed appointment has passed its end time without the patient attending.
     * This tests the notification sent when an appointment is marked as expired/no-show.
     */
    @Test
    void sendAppointmentExpiredEvent() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        // Build base appointment DTO
        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        baseDto.setPatientFullName("Mr. Ramesh Kumar");
        baseDto.setDoctorFullName("Dr. Priya Sharma");
        baseDto.setDoctorSpecialization("General Physician");

        // Appointment timing
        baseDto.setApptDate("10 Mar, 2026");
        baseDto.setApptTime("10:30 AM");

        // Appointment links
        baseDto.setPatientApptLink("https://example.com/appt/expired123");
        baseDto.setPatientNewApptLink("https://example.com/appt/new");

        // Build expired DTO
        ApptExpiredPatientDto expiredDto = new ApptExpiredPatientDto();
        expiredDto.setBaseNotificationDto(baseDto);

        // Send APPT_EXPIRED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_EXPIRED_PATIENT, recipient, expiredDto);
    }

    /**
     * Test: Appointment Completed Event Notification
     * Scenario: Confirmed appointment has been completed after consultation.
     * This tests the notification sent when appointment status changes to COMPLETED.
     */
    @Test
    void sendAppointmentCompletedEvent() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        recipient.setPhoneNumber("+919876543210");
        recipient.setWhatsappNumber("+919876543210");

        // Build base appointment DTO
        ApptBaseNotificationDto baseDto = new ApptBaseNotificationDto();
        baseDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));

        // Patient and Doctor details
        baseDto.setPatientFullName("Mr. Suresh Kumar");
        baseDto.setDoctorFullName("Dr. Anil Sharma");
        baseDto.setDoctorSpecialization("General Physician");

        // Appointment timing
        baseDto.setApptDate("12 Mar, 2026");
        baseDto.setApptTime("11:00 AM");

        // Appointment links
        baseDto.setPatientApptLink("https://example.com/appt/completed123");
        baseDto.setPatientNewApptLink("https://example.com/appt/new");

        // Send APPT_COMPLETED_PATIENT notification
        notificationSender.sendNotification(MessageTemplateKeys.APPT_COMPLETED_PATIENT, recipient, baseDto);
    }

}
