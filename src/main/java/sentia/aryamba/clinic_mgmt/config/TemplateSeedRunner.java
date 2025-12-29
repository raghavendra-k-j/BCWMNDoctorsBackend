package sentia.aryamba.clinic_mgmt.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.TemplateSeedService;

/**
 * Runs messaging template seeding on application startup if enabled via configuration.
 * <p>
 * Enable/disable via: app.seed.templates.enabled=true/false
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TemplateSeedRunner implements ApplicationRunner {

    private final TemplateSeedService templateSeedService;

    @Value("${app.seed.templates.enabled:false}")
    private boolean seedTemplatesEnabled;

    @Override
    public void run(ApplicationArguments args) {
        if (seedTemplatesEnabled) {
            log.info("Template seeding is ENABLED. Starting seed process...");
            try {
                templateSeedService.seedDefaultTemplates();
                log.info("Template seeding completed successfully on startup.");
            } catch (Exception e) {
                log.error("Template seeding failed on startup: {}", e.getMessage(), e);
            }
        } else {
            log.info("Template seeding is DISABLED. Skipping. Set app.seed.templates.enabled=true to enable.");
        }
    }
}
