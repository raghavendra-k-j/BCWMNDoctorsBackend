package sentia.aryamba.clinic_mgmt.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.PermissionSeedService;

/**
 * Runs permission seeding on application startup if enabled via configuration.
 * <p>
 * Enable/disable via: app.seed.permissions.enabled=true/false
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PermissionSeedRunner implements ApplicationRunner {

    private final PermissionSeedService permissionSeedService;

    @Value("${app.seed.permissions.enabled:false}")
    private boolean seedPermissionsEnabled;

    @Override
    public void run(ApplicationArguments args) {
        if (seedPermissionsEnabled) {
            log.info("Permission seeding is ENABLED. Starting seed process...");
            try {
                permissionSeedService.seedPermissions();
                log.info("Permission seeding completed successfully on startup.");
            } catch (Exception e) {
                log.error("Permission seeding failed on startup: {}", e.getMessage(), e);
            }
        } else {
            log.info("Permission seeding is DISABLED. Skipping. Set app.seed.permissions.enabled=true to enable.");
        }
    }
}
