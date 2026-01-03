package sentia.aryamba.clinic_mgmt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    /** Executor for general async operations */
    public static final String ASYNC_EXECUTOR = "asyncExecutor";

    /** Executor for email OTP delivery */
    public static final String VERIFICATION_EMAIL_EXECUTOR = "verificationEmailExecutor";

    /** Executor for phone (SMS/WhatsApp) OTP delivery */
    public static final String VERIFICATION_PHONE_EXECUTOR = "verificationPhoneExecutor";

    @Bean(name = ASYNC_EXECUTOR)
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(6);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("Async-Exec-");
        executor.initialize();
        return executor;
    }

    @Bean(name = VERIFICATION_EMAIL_EXECUTOR)
    public Executor verificationEmailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Async-VerifEmail-");
        executor.initialize();
        return executor;
    }

    @Bean(name = VERIFICATION_PHONE_EXECUTOR)
    public Executor verificationPhoneExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Async-VerifPhone-");
        executor.initialize();
        return executor;
    }

}
