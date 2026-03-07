package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for email template processing.
 * Properties can be overridden in application.properties using the prefix 'app.email.templates'.
 * <p>
 * Defaults:
 * app.email.templates.content-file = content.html
 * app.email.templates.subject-file = subject.txt
 * app.email.templates.base-path    = templates/email
 * <p>
 * Code Review: COMPLETED
 */
@Getter
@Component
@ConfigurationProperties(prefix = "app.email.templates")
public class EmailTemplateProperties {

    /**
     * Content file name within each template directory.
     */
    private final String contentFile;

    /**
     * Subject file name within each template directory.
     */
    private final String subjectFile;

    /**
     * Base path for email templates on the classpath.
     */
    private final String basePath;

    public EmailTemplateProperties(
            @DefaultValue("content.html") String contentFile,
            @DefaultValue("subject.txt") String subjectFile,
            @DefaultValue("templates/email") String basePath
    ) {
        this.contentFile = contentFile;
        this.subjectFile = subjectFile;
        this.basePath = basePath;
    }
}