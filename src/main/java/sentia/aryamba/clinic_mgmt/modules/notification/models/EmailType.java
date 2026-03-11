package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.Getter;

/**
 * Enum representing the type of email content.
 * Code Review: COMPLETED
 */
@Getter
public enum EmailType {
    HTML("text/html; charset=UTF-8", "HTML"),
    TEXT("text/plain; charset=UTF-8", "Plain Text");

    private final String contentType;
    private final String label;


    EmailType(String contentType, String label) {
        this.contentType = contentType;
        this.label = label;
    }
}
