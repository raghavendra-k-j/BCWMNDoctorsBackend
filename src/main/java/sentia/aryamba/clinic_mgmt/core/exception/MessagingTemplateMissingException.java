package sentia.aryamba.clinic_mgmt.core.exception;

/**
 * Exception thrown when a messaging template is missing or invalid.
 */
public class MessagingTemplateMissingException extends RuntimeException {

    private final String templateKey;
    private final Long facilityId;

    public MessagingTemplateMissingException(String templateKey, Long facilityId) {
        super(buildMessage(templateKey, facilityId));
        this.templateKey = templateKey;
        this.facilityId = facilityId;
    }

    public MessagingTemplateMissingException(String templateKey, Long facilityId, String additionalInfo) {
        super(buildMessage(templateKey, facilityId) + " " + additionalInfo);
        this.templateKey = templateKey;
        this.facilityId = facilityId;
    }

    private static String buildMessage(String templateKey, Long facilityId) {
        return String.format("Messaging template missing: '%s' for facility ID: %d. Please configure the template.",
                templateKey, facilityId);
    }

    public String getTemplateKey() {
        return templateKey;
    }

    public Long getFacilityId() {
        return facilityId;
    }
}
