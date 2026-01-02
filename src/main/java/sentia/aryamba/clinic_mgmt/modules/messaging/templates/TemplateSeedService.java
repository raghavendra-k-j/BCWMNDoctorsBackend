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
 * Templates are read from the messaging-templates directory where each subdirectory
 * represents a template with the folder name as the template key.
 * Each folder should contain:
 * - subject.txt (optional) - The email subject line
 * - content.txt (required) - The template content
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateSeedService {

    private final MessagingTemplateRepo messagingTemplateRepo;
    private final StaticResourcesConfig staticResourcesConfig;

    private static final String SUBJECT_FILE = "subject.txt";
    private static final String CONTENT_FILE = "content.txt";

    /**
     * Seeds default messaging templates by iterating through all folders
     * in the messaging-templates directory.
     */
    @Transactional
    public void seedDefaultTemplates() {
        String basePath = staticResourcesConfig.getMessagingTemplatesBasePath();
        log.info("Starting to seed messaging templates from folder: {}", basePath);

        Path templatesDir = Paths.get(basePath);

        if (!Files.exists(templatesDir)) {
            log.warn("Messaging templates directory not found: {}", templatesDir);
            return;
        }

        if (!Files.isDirectory(templatesDir)) {
            log.warn("Messaging templates path is not a directory: {}", templatesDir);
            return;
        }

        int seededCount = 0;
        int skippedCount = 0;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(templatesDir)) {
            for (Path folderPath : stream) {
                if (Files.isDirectory(folderPath)) {
                    boolean seeded = seedTemplate(folderPath);
                    if (seeded) {
                        seededCount++;
                    } else {
                        skippedCount++;
                    }
                }
            }
        } catch (IOException e) {
            log.error("Error reading messaging templates directory: {}", templatesDir, e);
        }

        log.info("Completed seeding messaging templates. Seeded: {}, Skipped: {}", seededCount, skippedCount);
    }

    /**
     * Seeds a single template from the given folder.
     * The folder name is used as the template key.
     *
     * @param folderPath Path to the template folder
     * @return true if template was seeded, false if skipped
     */
    private boolean seedTemplate(Path folderPath) {
        String templateKey = folderPath.getFileName().toString();

        if (templateExists(templateKey)) {
            log.debug("Template already exists, skipping: {}", templateKey);
            return false;
        }

        Path subjectFile = folderPath.resolve(SUBJECT_FILE);
        Path contentFile = folderPath.resolve(CONTENT_FILE);

        if (!Files.exists(contentFile)) {
            log.warn("Missing {} in template folder: {}", CONTENT_FILE, templateKey);
            return false;
        }

        try {
            String subject = readFileIfExists(subjectFile);
            String content = Files.readString(contentFile);

            MessagingTemplateEntity template = new MessagingTemplateEntity();
            template.setFacilityId(null);  // Default template (not facility-specific)
            template.setTemplateKey(templateKey);
            template.setSubject(subject);
            template.setContent(content);

            messagingTemplateRepo.save(template);
            log.info("Seeded template: {}", templateKey);
            return true;

        } catch (IOException e) {
            log.error("Error reading template files for: {}", templateKey, e);
            return false;
        }
    }

    /**
     * Reads file content if the file exists, returns null otherwise.
     *
     * @param filePath Path to the file
     * @return File content trimmed, or null if file doesn't exist
     * @throws IOException if there's an error reading the file
     */
    private String readFileIfExists(Path filePath) throws IOException {
        if (Files.exists(filePath)) {
            return Files.readString(filePath).trim();
        }
        return null;
    }

    /**
     * Checks if a default template with the given key already exists.
     *
     * @param templateKey The template key to check
     * @return true if template exists, false otherwise
     */
    private boolean templateExists(String templateKey) {
        return messagingTemplateRepo.findDefaultTemplateByTemplateKey(templateKey).isPresent();
    }
}
