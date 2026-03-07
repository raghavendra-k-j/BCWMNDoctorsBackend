package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Resolves email template fragments from the classpath.
 * Fragments are loaded from a configurable base path (default: templates/email/).
 * <p>Example: Fragment key "common/footer" resolves to "templates/email/common/footer.html"</p>
 * <p>
 * Code Review: COMPLETED
 */
@Component
@Validated
@RequiredArgsConstructor
public class ClasspathTemplateFragmentResolver implements TemplateFragmentResolver {

    private final EmailTemplateProperties properties;

    @Override
    public String resolve(@NotBlank String fragmentName) {
        String basePath = properties.getBasePath();
        String resourcePath = basePath + "/" + fragmentName + ".html";
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) {
                String errorMessage = String.format("Fragment '%s' not found at path '%s'", fragmentName, resourcePath);
                throw new TemplateFragmentNotFoundException(errorMessage);
            }
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            String errorMessage = String.format("Error loading fragment '%s' from path '%s': %s", fragmentName, resourcePath, e.getMessage());
            var exception = new TemplateFragmentNotFoundException(errorMessage);
            exception.initCause(e);
            throw exception;
        }
    }
}