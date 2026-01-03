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
}
