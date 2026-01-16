package sentia.aryamba.clinic_mgmt.modules.appointments.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class ApptThreadConfig {

    public static final String APPT_CREATE_NOTIFICATION_EXECUTOR = "apptCreateNotificationExecutor";
    public static final String APPT_CONFIRM_NOTIFICATION_EXECUTOR = "apptConfirmNotificationExecutor";
    public static final String APPT_RESCHEDULE_NOTIFICATION_EXECUTOR = "apptRescheduleNotificationExecutor";
    public static final String APPT_CANCEL_NOTIFICATION_EXECUTOR = "apptCancelNotificationExecutor";
    public static final String APPT_COMPLETED_NOTIFICATION_EXECUTOR = "apptCompletedNotificationExecutor";
    public static final String APPT_CANCEL_EVENT_EXECUTOR = "apptCancelEventExecutor";

    @Bean(name = APPT_CREATE_NOTIFICATION_EXECUTOR)
    public Executor apptCreateNotificationExecutor() {
        return createExecutor("Appt-Create-Notification-");
    }

    @Bean(name = APPT_CONFIRM_NOTIFICATION_EXECUTOR)
    public Executor apptConfirmNotificationExecutor() {
        return createExecutor("Appt-Confirm-Notification-");
    }

    @Bean(name = APPT_RESCHEDULE_NOTIFICATION_EXECUTOR)
    public Executor apptRescheduleNotificationExecutor() {
        return createExecutor("Appt-Resched-Notification-");
    }

    @Bean(name = APPT_CANCEL_NOTIFICATION_EXECUTOR)
    public Executor apptCancelNotificationExecutor() {
        return createExecutor("Appt-Cancel-Notification-");
    }

    @Bean(name = APPT_COMPLETED_NOTIFICATION_EXECUTOR)
    public Executor apptCompletedNotificationExecutor() {
        return createExecutor("Appt-Completed-Notification-");
    }

    @Bean(name = APPT_CANCEL_EVENT_EXECUTOR)
    public Executor apptCancelEventExecutor() {
        return createExecutor("Appt-Cancel-Event-");
    }

    private Executor createExecutor(String threadNamePrefix) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.initialize();
        return executor;
    }
}
