package sentia.aryamba.clinic_mgmt.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateSeedService;

/** Runs messaging template seeding on application startup if enabled. */
@Component
@Slf4j
@RequiredArgsConstructor
public class MessageTemplateSeedRunner implements ApplicationRunner {

    private final MessageTemplateSeedService templateSeedService;
    private final MessagingTemplateConfig messagingTemplateConfig;

    @Override
    public void run(ApplicationArguments args) {
        if (!messagingTemplateConfig.isDataSeedingEnabled()) {
            log.debug("Message template seeding is disabled.");
            return;
        }

        log.info("Message template seeding enabled. Starting...");
        try {
            templateSeedService.seedDefaultTemplates();
            log.info("Message template seeding completed.");
        } catch (Exception e) {
            log.error("Message template seeding failed: {}", e.getMessage(), e);
        }
    }
}
