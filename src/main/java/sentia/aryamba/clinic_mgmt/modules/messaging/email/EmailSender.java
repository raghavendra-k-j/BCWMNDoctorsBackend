package sentia.aryamba.clinic_mgmt.modules.messaging.email;

/**
 * Interface for email sending functionality.
 * Implementations should handle the actual email sending logic.
 */
public interface EmailSender {

    /**
     * Send an email based on the provided request.
     */
    EmailSenderRes sendEmail(EmailSenderReq request);

    /**
     * Send an email with facility context.
     */
    default EmailSenderRes sendEmail(Long facilityId, EmailSenderReq request) {
        return sendEmail(request);
    }
}
