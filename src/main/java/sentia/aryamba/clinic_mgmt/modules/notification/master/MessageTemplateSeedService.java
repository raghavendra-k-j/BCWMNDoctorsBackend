package sentia.aryamba.clinic_mgmt.modules.notification.master;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.config.MessagingTemplateConfig;
import sentia.aryamba.clinic_mgmt.config.StaticResourcesConfig;
import sentia.aryamba.clinic_mgmt.modules.notification.entities.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.notification.repos.MessagingTemplateRepo;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Seeds default messaging templates from the file system.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageTemplateSeedService {

    private final MessagingTemplateRepo messagingTemplateRepo;
    private final StaticResourcesConfig staticResourcesConfig;
    private final MessagingTemplateConfig messagingTemplateConfig;

    //#region Constants

    private static final Map<Channel, String> CHANNEL_FOLDERS = Map.of(Channel.EMAIL, "email", Channel.SMS, "sms", Channel.WHATSAPP, "whatsapp");
    private static final String SUBJECT_FILE = "subject.txt";
    private static final String CONTENT_HTML_FILE = "content.html";
    private static final String CONTENT_TXT_FILE = "content.txt";
    private static final String MASTER_JSON_FILE = "master.json";

    //#endregion

    /**
     * Seeds default templates by scanning channel folders for template directories.
     */
    @Transactional
    public void seedDefaultTemplates() {
        Path baseDir = Paths.get(staticResourcesConfig.getMessagingTemplatesBasePath());
        if (!Files.isDirectory(baseDir)) {
            log.warn("Messaging Templates directory not found: {}", baseDir);
            return;
        }

        boolean updateExistingEnabled = messagingTemplateConfig.isUpdateExistingEnabled();

        log.info("Seeding messaging templates from: {}", baseDir);
        log.info("Update existing templates: {}", updateExistingEnabled);

        Map<Channel, ChannelStats> stats = new EnumMap<>(Channel.class);
        for (Channel ch : Channel.values()) {
            stats.put(ch, new ChannelStats());
        }

        for (Channel channel : Channel.values()) {
            seedChannel(baseDir, channel, stats.get(channel));
        }

        logSummary(stats);
    }

    /**
     * Seeds all templates within a channel folder.
     */
    private void seedChannel(Path baseDir, Channel channel, ChannelStats stats) {
        Path channelDir = baseDir.resolve(CHANNEL_FOLDERS.get(channel));
        if (!Files.isDirectory(channelDir)) return;

        try (Stream<Path> folders = Files.list(channelDir).filter(Files::isDirectory)) {
            folders.forEach(folder -> seedOrUpdateTemplate(channel, folder, stats));
        } catch (IOException e) {
            log.error("Error reading {} templates", channel, e);
        }
    }

    /**
     * Seeds or updates a single template from the folder.
     */
    private void seedOrUpdateTemplate(Channel channel, Path folder, ChannelStats stats) {
        String templateKey = CHANNEL_FOLDERS.get(channel) + "." + folder.getFileName();

        Path contentFile = folder.resolve(channel == Channel.EMAIL ? CONTENT_HTML_FILE : CONTENT_TXT_FILE);

        if (!Files.exists(contentFile)) {
            log.warn("Missing content file: {}", templateKey);
            stats.errors++;
            return;
        }

        try {
            String newContent = Files.readString(contentFile);
            Path subjectFile = folder.resolve(SUBJECT_FILE);
            String newSubject = Files.exists(subjectFile) ? Files.readString(subjectFile).trim() : null;

            Optional<MessagingTemplateEntity> existingOpt = messagingTemplateRepo.findByFacilityIdIsNullAndTemplateKey(templateKey);

            if (existingOpt.isEmpty()) {
                createTemplate(templateKey, newSubject, newContent);
                stats.created++;
                log.debug("Created: {}", templateKey);
            } else if (messagingTemplateConfig.isUpdateExistingEnabled()) {
                MessagingTemplateEntity existing = existingOpt.get();
                if (hasContentChanged(existing, newSubject, newContent)) {
                    updateTemplate(existing, newSubject, newContent);
                    stats.updated++;
                    log.debug("Updated: {}", templateKey);
                } else {
                    stats.skipped++;
                }
            } else {
                stats.skipped++;
            }
        } catch (IOException e) {
            log.error("Failed to seed: {}", templateKey, e);
            stats.errors++;
        }
    }

    //#region Template Operations

    private void createTemplate(String templateKey, String subject, String content) {
        MessagingTemplateEntity template = new MessagingTemplateEntity();
        template.setFacilityId(null);
        template.setTemplateKey(templateKey);
        template.setSubject(subject);
        template.setContent(content);
        messagingTemplateRepo.save(template);
    }

    private void updateTemplate(MessagingTemplateEntity template, String subject, String content) {
        template.setSubject(subject);
        template.setContent(content);
        messagingTemplateRepo.save(template);
    }

    private boolean hasContentChanged(MessagingTemplateEntity existing, String newSubject, String newContent) {
        return !Objects.equals(existing.getSubject(), newSubject) || !Objects.equals(existing.getContent(), newContent);
    }

    //#endregion

    //#region Summary Logging

    private void logSummary(Map<Channel, ChannelStats> stats) {
        int totalCreated = 0, totalUpdated = 0, totalSkipped = 0, totalErrors = 0;

        log.info("─────────────────────────────────────────────────────");
        for (Channel channel : Channel.values()) {
            ChannelStats s = stats.get(channel);
            log.info("  {} → Created: {}, Updated: {}, Skipped: {}, Errors: {}", String.format("%-10s", channel.name()), s.created, s.updated, s.skipped, s.errors);
            totalCreated += s.created;
            totalUpdated += s.updated;
            totalSkipped += s.skipped;
            totalErrors += s.errors;
        }
        log.info("─────────────────────────────────────────────────────");
        log.info("  TOTAL      → Created: {}, Updated: {}, Skipped: {}, Errors: {}", totalCreated, totalUpdated, totalSkipped, totalErrors);
    }

    private static class ChannelStats {
        int created = 0;
        int updated = 0;
        int skipped = 0;
        int errors = 0;
    }

    //#endregion
}
