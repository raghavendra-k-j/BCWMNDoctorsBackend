package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCaseHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NotificationTemplateCacheManager implements ApplicationRunner {

    private final NotificationUseCaseHandler notificationUseCaseHandler;
    private Map<NotificationUseCase, NotificationChannelDTO> templateCache = new ConcurrentHashMap<>();

    public NotificationTemplateCacheManager(NotificationUseCaseHandler notificationUseCaseHandler) {
        this.notificationUseCaseHandler = notificationUseCaseHandler;
    }

    private void loadCache() {
        try {
            log.info("Starting NotificationTemplateCacheManager");

            templateCache = notificationUseCaseHandler.fetchAllUseCase()
                                                      .stream()
                                                      .collect(Collectors.toMap(dto -> NotificationUseCase.from(dto.getNotifName()), Function.identity()));

            log.info("No of Cache loaded for Notification Template : [{}]", templateCache.size());
        } catch (Exception e) {
            log.error("Error loading NotificationTemplateCacheManager", e);
        }
    }

    public NotificationChannelDTO getByUseCase(NotificationUseCase useCase) {
        NotificationChannelDTO dto = templateCache.get(useCase);
        if (dto==null) {
            dto = notificationUseCaseHandler.fetchUseCaseDetailsByUseCase(useCase);
            templateCache.put(useCase,dto);
        }
        return dto;
    }

    public Collection<NotificationChannelDTO> getAll() {
        return templateCache.values();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        loadCache();
    }
}

