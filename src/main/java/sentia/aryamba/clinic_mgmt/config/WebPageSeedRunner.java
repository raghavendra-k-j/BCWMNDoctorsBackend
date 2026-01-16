package sentia.aryamba.clinic_mgmt.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageSeedService;

/**
 * Runs web page seeding on application startup if enabled via configuration.
 * <p>
 * Enable/disable via: app.seed.webpages.enabled=true/false
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WebPageSeedRunner implements ApplicationRunner {

    private final WebPageSeedService webPageSeedService;

    @Value("${app.seed.webpages.enabled:false}")
    private boolean seedWebPagesEnabled;

    @Override
    public void run(ApplicationArguments args) {
        if (seedWebPagesEnabled) {
            log.info("Web page seeding is ENABLED. Starting seed process...");
            try {
                webPageSeedService.seedDefaultWebPages();
                log.info("Web page seeding completed successfully on startup.");
            } catch (Exception e) {
                log.error("Web page seeding failed on startup: {}", e.getMessage(), e);
            }
        } else {
            log.info("Web page seeding is DISABLED. Skipping. Set app.seed.webpages.enabled=true to enable.");
        }
    }
}
