package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;



/**
 * Mock implementation of EmailSender that logs the email instead of sending it.
 * Useful for development and testing environments.
 */
@Slf4j
@Service("mockEmailSender")
public class MockEmailSender implements EmailSender {

    //#region Implementation

    @Override
    public EmailSenderRes sendEmail(EmailSenderReq request) {
        log.debug("============== MOCK EMAIL SENDER ==============");
        log.debug("To: {}", request.getTo());
        log.debug("Subject: {}", request.getSubject());
        log.debug("Type: {}", request.getType());
        log.debug("Body Preview: {}", truncateBody(request.getBody()));
        log.debug("===============================================");
        
        return EmailSenderRes.success();
    }

    /**
     * Send an email with facility context (Mock).
     */
    @Override
    public EmailSenderRes sendEmail(Long facilityId, EmailSenderReq request) {
        log.debug("============== MOCK EMAIL SENDER (Facility: {}) ==============", facilityId);
        log.debug("To: {}", request.getTo());
        log.debug("Subject: {}", request.getSubject());
        return sendEmail(request);
    }
    
    //#endregion

    //#region Private Helpers

    /**
     * Truncates the body for logging.
     */
    private String truncateBody(String body) {
        if (body == null) {
            return "[null]";
        }
        if (body.length() <= 200) {
            return body;
        }
        return body.substring(0, 200) + "... [truncated]";
    }

    //#endregion
}
