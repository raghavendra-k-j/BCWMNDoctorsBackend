package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case;

import java.util.Arrays;

// Enum representing the notification use case defined in NotificationChannelMaster table
public enum NotificationUseCase {
    PatientRegistrationSuccess,
    DoctorStaffRegistrationSuccess,
    FirstTimeOTPAuthentication,
    OTPLoginVerification,
    AppointmentBookingConfirmationDoctor,
    AppointmentBookingConfirmationPatient,
    AppointmentReminderPatient,
    AppointmentReminderDoctor,
    AppointmentReschedule,
    AppointmentCancelledPatient,
    AppointmentCancelledDoctor,
    MissedAppointmentAlertPatient,
    FollowupDueReminder,
    PaymentInitiate,
    PaymentSuccess,
    PaymentPending,
    PaymentFailure,
    ForgotPassword,
    ResetPassword,
    ChangePassword,
    PasswordExpiry,
    EmailVerification,
    MobileNumberVerification,
    OnlineConsultationPaymentInitiate,
    PostConsultationReport,
    AppointmentCompletedPatient;


    public static NotificationUseCase from(String value) {
        return Arrays.stream(values())
                     .filter(v -> v.name().equalsIgnoreCase(value))
                     .findFirst()
                     .orElseThrow(() -> new IllegalArgumentException("Invalid notification code: " + value));
    }
}
