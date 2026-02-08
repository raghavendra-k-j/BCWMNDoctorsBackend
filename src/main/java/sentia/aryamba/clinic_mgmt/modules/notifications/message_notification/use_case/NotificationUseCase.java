package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case;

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
    OnlineConsultationPaymentInitiate,
    PaymentSuccess,
    PaymentPending,
    PaymentFailure,
    ForgotPassword,
    ResetPassword,
    ChangePassword,
    PasswordExpiry,
    EmailVerification,
    MobileNumberVerification
    }
