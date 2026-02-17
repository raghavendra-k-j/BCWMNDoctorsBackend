package sentia.aryamba.clinic_mgmt.modules.appointments.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutorService;

@Configuration
public class ApptThreadConfiguration {

    public static final String APPT_NOTIFICATION_EXECUTOR = "appt-notification-executor";

    @Bean(name = APPT_NOTIFICATION_EXECUTOR)
    public ExecutorService apptNotificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Appt-Notification-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor.getThreadPoolExecutor();
    }
}