package sentia.aryamba.clinic_mgmt.modules.notification.models;

/**
 * Enum representing the type of email content.
 */
public enum EmailType {
    HTML("text/html; charset=UTF-8", "HTML"),
    TEXT("text/plain; charset=UTF-8", "Plain Text");

    //#region Fields

    private final String contentType;
    private final String label;

    //#endregion

    //#region Constructors

    EmailType(String contentType, String label) {
        this.contentType = contentType;
        this.label = label;
    }

    //#endregion

    //#region Getters

    public String getContentType() {
        return contentType;
    }

    public String getLabel() {
        return label;
    }

    //#endregion
}
