package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

/**
 * Thrown when a {@link TemplateFragmentResolver} cannot find a fragment by name.
 * Code Review: COMPLETED
 */
public class TemplateFragmentNotFoundException extends RuntimeException {
    public TemplateFragmentNotFoundException(String message) {
        super(message);
    }
}