package sentia.aryamba.clinic_mgmt.modules.messaging.email;

/**
 * Interface for email sending functionality.
 * Implementations should handle the actual email sending logic.
 */
public interface EmailSender {

    /**
     * Send an email based on the provided request.
     *
     * @param request the email request containing recipient, subject, body, and type
     * @return EmailSenderRes indicating success or failure
     */
    EmailSenderRes sendEmail(EmailSenderReq request);
}
