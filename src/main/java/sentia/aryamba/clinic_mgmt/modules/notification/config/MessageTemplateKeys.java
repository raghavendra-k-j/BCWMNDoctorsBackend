package sentia.aryamba.clinic_mgmt.modules.notification.config;

/** Registry for Messaging Template Keys. */
public final class MessageTemplateKeys {

    private MessageTemplateKeys() {}


    public static final String ACCOUNT_CREATED_PATIENT = "REG_PATIENT";
    public static final String ACCOUNT_CREATED_STAFF = "REG_DOCTOR_STAFF";
    public static final String ACCOUNT_SETUP_EMAIL_VERIFICATION = "OTP_FIRST_TIME";
    public static final String FORGOT_PASSWORD_EMAIL_OTP = "PASSWORD_FORGOT";


    public static final String APPT_CREATED_PATIENT = "PAYMENT_INITIATE_ONLINE";
    public static final String APPT_CONFIRMED_PATIENT = "APPT_BOOK_CONFIRM_PATIENT";
    public static final String APPT_RESCHEDULED_PATIENT = "APPT_RESCHEDULE";
    public static final String APPT_CANCELLED_PATIENT = "APPT_CANCEL_PATIENT";
    public static final String APPT_EXPIRED_PATIENT = "APPT_MISSED_PATIENT";
    public static final String APPT_COMPLETED_PATIENT = "APPT_COMPLETED_PATIENT";

    //#region Verification Templates

    public static final String EMAIL_VERIFICATION = "email.verification";
    public static final String SMS_VERIFICATION = "sms.verification";
    public static final String WHATSAPP_VERIFICATION = "whatsapp.verification";

    //#endregion

    //#region Appointment Templates

    public static final String EMAIL_APPT_CREATED_PATIENT = "email.appt-created-patient";
    public static final String EMAIL_APPT_CREATED_DOCTOR = "email.appt-created-doctor";
    public static final String EMAIL_APPT_CONFIRMED_PATIENT = "email.appt-confirmed-patient";
    public static final String EMAIL_APPT_CONFIRMED_DOCTOR = "email.appt-confirmed-doctor";
    public static final String EMAIL_APPT_RESCHEDULED_PATIENT = "email.appt-rescheduled-patient";
    public static final String EMAIL_APPT_RESCHEDULED_DOCTOR = "email.appt-rescheduled-doctor";
    public static final String EMAIL_APPT_CANCELLED_PATIENT = "email.appt-cancelled-patient";
    public static final String EMAIL_APPT_CANCELLED_DOCTOR = "email.appt-cancelled-doctor";

    public static final String SMS_APPT_CREATED_PATIENT = "sms.appt-created-patient";
    public static final String SMS_APPT_CREATED_DOCTOR = "sms.appt-created-doctor";
    public static final String SMS_APPT_CONFIRMED_PATIENT = "sms.appt-confirmed-patient";
    public static final String SMS_APPT_CONFIRMED_DOCTOR = "sms.appt-confirmed-doctor";
    public static final String SMS_APPT_RESCHEDULED_PATIENT = "sms.appt-rescheduled-patient";
    public static final String SMS_APPT_RESCHEDULED_DOCTOR = "sms.appt-rescheduled-doctor";
    public static final String SMS_APPT_CANCELLED_PATIENT = "sms.appt-cancelled-patient";
    public static final String SMS_APPT_CANCELLED_DOCTOR = "sms.appt-cancelled-doctor";

    public static final String WHATSAPP_APPT_CREATED_PATIENT = "whatsapp.appt-created-patient";
    public static final String WHATSAPP_APPT_CREATED_DOCTOR = "whatsapp.appt-created-doctor";
    public static final String WHATSAPP_APPT_CONFIRMED_PATIENT = "whatsapp.appt-confirmed-patient";
    public static final String WHATSAPP_APPT_CONFIRMED_DOCTOR = "whatsapp.appt-confirmed-doctor";
    public static final String WHATSAPP_APPT_RESCHEDULED_PATIENT = "whatsapp.appt-rescheduled-patient";
    public static final String WHATSAPP_APPT_RESCHEDULED_DOCTOR = "whatsapp.appt-rescheduled-doctor";
    public static final String WHATSAPP_APPT_CANCELLED_PATIENT = "whatsapp.appt-cancelled-patient";
    public static final String WHATSAPP_APPT_CANCELLED_DOCTOR = "whatsapp.appt-cancelled-doctor";

    //#endregion

    //#region User Token Templates

    //#region Account Setup

    public static final String EMAIL_ACCOUNT_SETUP_STAFF = "email.account-setup-staff";
    public static final String EMAIL_ACCOUNT_SETUP_PATIENT = "email.account-setup-patient";
    public static final String SMS_ACCOUNT_SETUP_STAFF = "sms.account-setup-staff";
    public static final String SMS_ACCOUNT_SETUP_PATIENT = "sms.account-setup-patient";
    public static final String WHATSAPP_ACCOUNT_SETUP_STAFF = "whatsapp.account-setup-staff";
    public static final String WHATSAPP_ACCOUNT_SETUP_PATIENT = "whatsapp.account-setup-patient";

    //#endregion

    //#region Password Reset

    public static final String EMAIL_PASSWORD_RESET = "email.password-reset";
    public static final String SMS_PASSWORD_RESET = "sms.password-reset";
    public static final String WHATSAPP_PASSWORD_RESET = "whatsapp.password-reset";

    //#endregion

    //#endregion
}
