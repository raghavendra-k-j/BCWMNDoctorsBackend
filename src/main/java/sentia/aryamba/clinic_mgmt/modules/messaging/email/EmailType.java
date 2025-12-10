package sentia.aryamba.clinic_mgmt.modules.messaging.email;

/**
 * Enum representing the type of email content.
 */
public enum EmailType {
    HTML("text/html; charset=UTF-8", "HTML"),
    TEXT("text/plain; charset=UTF-8", "Plain Text");

    private final String contentType;
    private final String label;

    EmailType(String contentType, String label) {
        this.contentType = contentType;
        this.label = label;
    }

    public String getContentType() {
        return contentType;
    }

    public String getLabel() {
        return label;
    }
}
