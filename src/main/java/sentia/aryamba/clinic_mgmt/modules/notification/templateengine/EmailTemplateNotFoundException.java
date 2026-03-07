package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

/**
 * Exception thrown when an email template cannot be found on the classpath.
 * Code Review: COMPLETED
 */
public class EmailTemplateNotFoundException extends RuntimeException {

    public EmailTemplateNotFoundException(String templateId, String fileName) {
        super(String.format("Email template not found: %s/%s", templateId, fileName));
    }

    public EmailTemplateNotFoundException(String resourcePath) {
        super(String.format("Email template resource not found: %s", resourcePath));
    }
}