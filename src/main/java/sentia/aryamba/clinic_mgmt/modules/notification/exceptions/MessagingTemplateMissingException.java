package sentia.aryamba.clinic_mgmt.modules.notification.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.core.exception.AppException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;

/**
 * Exception thrown when a messaging template is missing or invalid.
 */
@Getter
public class MessagingTemplateMissingException extends AppException {

    private final String templateKey;
    private final Long facilityId;

    public MessagingTemplateMissingException(String templateKey, Long facilityId) {
        super(buildMessage(templateKey, facilityId));
        this.templateKey = templateKey;
        this.facilityId = facilityId;
        initExceptionDetails();
    }

    public MessagingTemplateMissingException(String templateKey, Long facilityId, String additionalInfo) {
        super(buildMessage(templateKey, facilityId) + " " + additionalInfo);
        this.templateKey = templateKey;
        this.facilityId = facilityId;
        initExceptionDetails();
    }

    private void initExceptionDetails() {
        this.setErrorCode("TEMPLATE_MISSING");
        this.setSeverity(Severity.CRITICAL);
        this.setTitle("Messaging Template Missing");
        this.setDetail(String.format("The required messaging template '%s' is not configured for facility %s.", templateKey, facilityId));
        this.setData(java.util.Map.of(
                "templateKey", templateKey,
                "facilityId", facilityId != null ? facilityId : "Global"
        ));
    }

    private static String buildMessage(String templateKey, Long facilityId) {
        return String.format("Messaging template missing: '%s' for facility ID: %s. Please configure the template.", templateKey, facilityId);
    }

}
