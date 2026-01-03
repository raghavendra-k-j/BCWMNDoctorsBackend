package sentia.aryamba.clinic_mgmt.modules.messaging.templates;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.config.StaticResourcesConfig;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Service to seed default messaging templates from the file system.
 * 
 * Expected structure:
 * messaging-templates/
 *   {channel}/           (email, sms, whatsapp)
 *     {templateName}/    (folder name = template name)
 *       subject.txt      (optional, email subject line)
 *       content.html     (or content.txt, the template body)
 *
 * Generated Key: {channel}.{templateName} (e.g., "email.verification")
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateSeedService {

    private final MessagingTemplateRepo messagingTemplateRepo;
    private final StaticResourcesConfig staticResourcesConfig;

    private static final String SUBJECT_FILE = "subject.txt";
    private static final String CONTENT_HTML_FILE = "content.html";
    private static final String CONTENT_TXT_FILE = "content.txt";

    /**
     * Seeds default messaging templates by iterating through channel folders.
     */
    @Transactional
    public void seedDefaultTemplates() {
        String basePath = staticResourcesConfig.getMessagingTemplatesBasePath();
        log.info("Starting to seed messaging templates from: {}", basePath);

        Path templatesDir = Paths.get(basePath);
        if (!validateDirectory(templatesDir)) return;

        int seededCount = 0;

        // Process each supported channel folder
        seededCount += seedChannelTemplates(templatesDir, "email");
        seededCount += seedChannelTemplates(templatesDir, "sms");
        seededCount += seedChannelTemplates(templatesDir, "whatsapp");

        log.info("Completed seeding messaging templates. Total seeded: {}", seededCount);
    }

    private int seedChannelTemplates(Path baseDir, String channel) {
        Path channelDir = baseDir.resolve(channel);
        if (!Files.exists(channelDir) || !Files.isDirectory(channelDir)) {
            log.debug("Channel directory not found or empty: {}", channel);
            return 0;
        }

        int count = 0;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(channelDir)) {
            for (Path templateFolder : stream) {
                if (Files.isDirectory(templateFolder)) {
                    boolean seeded = seedTemplate(channel, templateFolder);
                    if (seeded) count++;
                }
            }
        } catch (IOException e) {
            log.error("Error reading templates for channel: {}", channel, e);
        }
        return count;
    }

    /**
     * Seeds a single template from the given folder.
     * Folder structure:
     *   {templateName}/
     *     subject.txt   (optional)
     *     content.html  (or content.txt, required)
     */
    private boolean seedTemplate(String channel, Path templateFolder) {
        String templateName = templateFolder.getFileName().toString();
        String templateKey = channel + "." + templateName;

        if (templateExists(templateKey)) {
            log.debug("Template already exists, skipping: {}", templateKey);
            return false;
        }

        // Determine content file (prefer HTML, fallback to TXT)
        Path contentFile = templateFolder.resolve(CONTENT_HTML_FILE);
        if (!Files.exists(contentFile)) {
            contentFile = templateFolder.resolve(CONTENT_TXT_FILE);
        }

        if (!Files.exists(contentFile)) {
            log.warn("Missing content file in template folder: {}", templateKey);
            return false;
        }

        try {
            // Read content
            String content = Files.readString(contentFile);

            // Read subject (optional)
            String subject = null;
            Path subjectFile = templateFolder.resolve(SUBJECT_FILE);
            if (Files.exists(subjectFile)) {
                subject = Files.readString(subjectFile).trim();
            }

            // Save template
            MessagingTemplateEntity template = new MessagingTemplateEntity();
            template.setFacilityId(null); // Default template (not facility-specific)
            template.setTemplateKey(templateKey);
            template.setContent(content);
            template.setSubject(subject);

            messagingTemplateRepo.save(template);
            log.info("Seeded template: {}", templateKey);
            return true;

        } catch (IOException e) {
            log.error("Failed to seed template: {}", templateKey, e);
            return false;
        }
    }

    private boolean validateDirectory(Path dir) {
        if (!Files.exists(dir)) {
            log.warn("Messaging templates directory not found: {}", dir);
            return false;
        }
        if (!Files.isDirectory(dir)) {
            log.warn("Messaging templates path is not a directory: {}", dir);
            return false;
        }
        return true;
    }

    private boolean templateExists(String templateKey) {
        return messagingTemplateRepo.findDefaultTemplateByTemplateKey(templateKey).isPresent();
    }
}
