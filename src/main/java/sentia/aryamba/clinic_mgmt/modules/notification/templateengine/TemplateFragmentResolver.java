package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import jakarta.validation.constraints.NotBlank;

/**
 * A functional interface that resolves a fragment name to its raw template string.
 * Code Review: COMPLETED
 */
@FunctionalInterface
public interface TemplateFragmentResolver {

    /**
     * Resolves a logical fragment name to its raw template string.
     *
     * @param fragmentName The logical name of the fragment
     * @return The raw template string, or null if not found.
     */
    String resolve(@NotBlank String fragmentName);
}
