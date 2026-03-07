package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Service for processing email templates from the classpath.
 * Handles loading templates, resolving fragments, and processing with Thymeleaf.
 *
 * <p>Template structure expected:</p>
 * <pre>
 * templates/email/
 * ├── account-created-patient/
 * │   ├── content.html
 * │   └── subject.txt
 * └── common/
 *     └── footer.html
 * </pre>
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Validated
@RequiredArgsConstructor
public class EmailTemplateProcessor {

    private static final Logger logger = LoggerFactory.getLogger(EmailTemplateProcessor.class);

    private final AppTemplateEngine templateEngine;
    private final ClasspathTemplateFragmentResolver fragmentResolver;
    private final EmailTemplateProperties properties;

    /**
     * Processes an email template and returns both subject and content.
     *
     * @param templateId The template directory name (e.g., "account-created-patient")
     * @param context    The Thymeleaf context with variables
     * @return ProcessedEmailTemplate containing processed subject and content
     * @throws EmailTemplateNotFoundException if the template files cannot be found
     */
    public ProcessedEmailTemplate process(
            @NotBlank String templateId,
            @NotNull Context context
    ) {
        String rawSubject = loadTemplateFile(templateId, properties.getSubjectFile());
        String rawContent = loadTemplateFile(templateId, properties.getContentFile());
        String subject = templateEngine.processText(rawSubject, context, fragmentResolver);
        String content = templateEngine.processHtml(rawContent, context, fragmentResolver);
        return new ProcessedEmailTemplate(subject, content);
    }

    /**
     * Loads a template file from the classpath.
     *
     * @param templateId The template directory name
     * @param fileName   The file name to load (e.g., "content.html", "subject.txt")
     * @return The file content as a string
     * @throws EmailTemplateNotFoundException if the file cannot be found or read
     */
    private String loadTemplateFile(String templateId, String fileName) {
        String resourcePath = properties.getBasePath() + File.separator + templateId + File.separator + fileName;
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) {
                throw new EmailTemplateNotFoundException(templateId, fileName);
            }
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new EmailTemplateNotFoundException(resourcePath);
        }
    }
}
