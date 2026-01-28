package sentia.aryamba.clinic_mgmt.modules.appointments.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

@Configuration
public class ApptThreadConfig {

    public static final String APPT_CREATE_NOTIFICATION_EXECUTOR = "apptCreateNotificationExecutor";
    public static final String APPT_CONFIRM_NOTIFICATION_EXECUTOR = "apptConfirmNotificationExecutor";
    public static final String APPT_RESCHEDULE_NOTIFICATION_EXECUTOR = "apptRescheduleNotificationExecutor";
    public static final String APPT_CANCEL_NOTIFICATION_EXECUTOR = "apptCancelNotificationExecutor";
    public static final String APPT_COMPLETED_NOTIFICATION_EXECUTOR = "apptCompletedNotificationExecutor";
    public static final String APPT_CANCEL_EVENT_EXECUTOR = "apptCancelEventExecutor";

    public static final String APPT_CREATED_EVENT_EXECUTOR = "apptCreatedEventExecutor";
    public static final String APPT_UPDATED_EVENT_EXECUTOR = "apptUpdatedEventExecutor";
    public static final String APPT_CONFIRMED_EVENT_EXECUTOR = "apptConfirmedEventExecutor";
    public static final String APPT_POST_CANCEL_PAYMENT_ACCEPTED_EXECUTOR = "apptPostCancelPaymentAcceptedExecutor";
    public static final String APPT_REFUND_EXECUTOR = "apptRefundExecutor";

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

    @Bean(name = APPT_CREATED_EVENT_EXECUTOR)
    public Executor apptCreatedEventExecutor() {
        return createExecutor("Appt-Created-Event-");
    }

    @Bean(name = APPT_UPDATED_EVENT_EXECUTOR)
    public Executor apptUpdatedEventExecutor() {
        return createExecutor("Appt-Updated-Event-");
    }

    @Bean(name = APPT_CONFIRMED_EVENT_EXECUTOR)
    public ExecutorService apptConfirmedEventExecutor() {
        return createExecutorService("Appt-Confirmed-Event-");
    }

    @Bean(name = APPT_POST_CANCEL_PAYMENT_ACCEPTED_EXECUTOR)
    public ExecutorService apptPostCancelPaymentAcceptedExecutor() {
        return createExecutorService("Appt-PostCancel-PaymentAccepted-");
    }

    @Bean(name = APPT_REFUND_EXECUTOR)
    public ExecutorService apptRefundExecutor() {
        return createExecutorService("Appt-Refund-");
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

    private ExecutorService createExecutorService(String threadNamePrefix) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.initialize();
        return executor.getThreadPoolExecutor();
    }

}
