package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;

@Component
public class NotificationAuditLogger {

    private static final Logger NOTIFICATION_LOGGER = LoggerFactory.getLogger("NOTIFICATION_LOGGER");

    public void log(NotificationUseCase useCase, String platform, String phone, String status, String message) {

        MDC.put("useCase", useCase.name());
        MDC.put("platform", platform);
        MDC.put("phone", phone);
        MDC.put("status", status);
        NOTIFICATION_LOGGER.info(message);

        MDC.clear();
    }
}

