package sentia.aryamba.clinic_mgmt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Exposes the application clock so time-based services can share one source of time
 * and override it during tests when needed.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock applicationClock(AppConfig appConfig) {
        return Clock.system(appConfig.getZoneId());
    }
}
