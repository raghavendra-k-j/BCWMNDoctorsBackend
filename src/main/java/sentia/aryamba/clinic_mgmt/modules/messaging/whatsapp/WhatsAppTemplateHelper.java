package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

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
public class WhatsAppTemplateHelper {

    private final StaticResourcesConfig staticResourcesConfig;

    public String loadAndRender(String templateName, Map<String, Object> context) {
        String filePath = staticResourcesConfig.getWhatsappTemplatePath(templateName);
        String template = loadTemplateFile(filePath);
        return renderTemplate(template, context);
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
                throw new StaticResourceNotFoundException("WhatsApp template not found: " + filePath);
            }
            return Files.readString(path);
        } catch (IOException e) {
            throw new StaticResourceNotFoundException("WhatsApp template could not be read: " + filePath);
        }
    }
}
