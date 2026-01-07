package sentia.aryamba.clinic_mgmt.modules.messaging.constants;

/**
 * Registry for Messaging Template Keys.
 * Centralizes keys used for Email, SMS, and WhatsApp templates.
 */
public final class MessageTemplateKeys {

    private MessageTemplateKeys() {
        // Private constructor to prevent instantiation
    }

    //#region Verification Templates

    /**
     * Template key for Email Verification OTP.
     * Expected placeholders: {{otp}}
     */
    public static final String EMAIL_VERIFICATION = "email.verification";

    /**
     * Template key for SMS Verification OTP.
     * Expected placeholders: {{otp}}
     */
    public static final String SMS_VERIFICATION = "sms.verification";

    /**
     * Template key for WhatsApp Verification OTP.
     * Expected placeholders: {{otp}}
     */
    public static final String WHATSAPP_VERIFICATION = "whatsapp.verification";

    //#endregion

    //#region Appointment Templates

    /**
     * Appointment Created - Patient Email.
     * Sent when appointment is booked, pending payment.
     */
    public static final String EMAIL_APPT_CREATED_PATIENT = "email.appt-created-patient";

    /**
     * Appointment Created - Doctor Email.
     * Notifies doctor of new appointment booking.
     */
    public static final String EMAIL_APPT_CREATED_DOCTOR = "email.appt-created-doctor";

    /**
     * Appointment Confirmed - Patient Email.
     * Sent when payment is received and appointment is confirmed.
     */
    public static final String EMAIL_APPT_CONFIRMED_PATIENT = "email.appt-confirmed-patient";

    /**
     * Appointment Confirmed - Doctor Email.
     * Notifies doctor that appointment is confirmed.
     */
    public static final String EMAIL_APPT_CONFIRMED_DOCTOR = "email.appt-confirmed-doctor";

    /**
     * Appointment Rescheduled - Patient Email.
     * Sent when appointment time is changed.
     */
    public static final String EMAIL_APPT_RESCHEDULED_PATIENT = "email.appt-rescheduled-patient";

    /**
     * Appointment Rescheduled - Doctor Email.
     * Notifies doctor of schedule change.
     */
    public static final String EMAIL_APPT_RESCHEDULED_DOCTOR = "email.appt-rescheduled-doctor";

    /**
     * Appointment Cancelled - Patient Email.
     * Sent when appointment is cancelled.
     */
    public static final String EMAIL_APPT_CANCELLED_PATIENT = "email.appt-cancelled-patient";

    /**
     * Appointment Cancelled - Doctor Email.
     * Notifies doctor of cancellation.
     */
    public static final String EMAIL_APPT_CANCELLED_DOCTOR = "email.appt-cancelled-doctor";

    //#endregion

    //#region User Token Templates

    /**
     * Account Setup - Staff Email.
     * Sent when a new staff member is created with a one-click login link.
     */
    public static final String EMAIL_ACCOUNT_SETUP_STAFF = "email.account-setup-staff";

    /**
     * Account Setup - Patient Email.
     * Sent when a new patient is created with a one-click login link.
     */
    public static final String EMAIL_ACCOUNT_SETUP_PATIENT = "email.account-setup-patient";

    /**
     * Password Reset - Staff Email.
     * Sent when a staff member requests password reset with a one-click login link.
     */
    public static final String EMAIL_PASSWORD_RESET_STAFF = "email.password-reset-staff";

    /**
     * Password Reset - Patient Email.
     * Sent when a patient requests password reset with a one-click login link.
     */
    public static final String EMAIL_PASSWORD_RESET_PATIENT = "email.password-reset-patient";

    //#endregion
}
