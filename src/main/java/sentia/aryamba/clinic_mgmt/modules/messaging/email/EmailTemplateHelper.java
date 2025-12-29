package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.StaticResourcesConfig;
import sentia.aryamba.clinic_mgmt.core.exception.StaticResourceNotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailTemplateHelper {

    private final StaticResourcesConfig staticResourcesConfig;

    private static final String SUBJECT_PREFIX = "Subject:";
    private static final String DEFAULT_SUBJECT = "Notification";

    public EmailTemplateContent loadAndRender(String templateName, Map<String, Object> context) {
        String filePath = staticResourcesConfig.getEmailTemplatePath(templateName);
        String rawTemplate = loadTemplateFile(filePath);
        return parseAndRender(rawTemplate, context);
    }

    private EmailTemplateContent parseAndRender(String rawTemplate, Map<String, Object> context) {
        String subject = DEFAULT_SUBJECT;
        String body = rawTemplate;

        if (rawTemplate.startsWith(SUBJECT_PREFIX)) {
            int newlineIndex = rawTemplate.indexOf('\n');
            if (newlineIndex > 0) {
                subject = rawTemplate.substring(SUBJECT_PREFIX.length(), newlineIndex).trim();
                body = rawTemplate.substring(newlineIndex + 1);
            }
        }

        return new EmailTemplateContent(
                renderTemplate(subject, context),
                renderTemplate(body, context)
        );
    }

    private String renderTemplate(String template, Map<String, Object> placeholders) {
        String result = template;
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace("{{" + entry.getKey() + "}}", value);
        }
        return result;
    }

    private String loadTemplateFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                throw new StaticResourceNotFoundException("Email template not found: " + filePath);
            }
            return Files.readString(path);
        } catch (IOException e) {
            throw new StaticResourceNotFoundException("Email template could not be read: " + filePath);
        }
    }
}
