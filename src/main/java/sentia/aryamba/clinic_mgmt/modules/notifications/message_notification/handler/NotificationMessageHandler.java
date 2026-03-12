package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.MessengerUtils;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.constants.MessengerConstants;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.manager.NotificationManager;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.AbstractNotifiableData;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.TemplateParamsData;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.NotificationMode;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.NotificationModeFactory;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.NotificationTemplateCacheManager;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// Handles triggering notifications through configured channels from the NotificationChannelMaster Table
@Slf4j
@Component
public class NotificationMessageHandler {

    private final NotificationTemplateCacheManager notificationTemplateCacheManager;
    private final MessengerUtils messengerUtils;
    private final NotificationModeFactory notificationModeFactory;

    public NotificationMessageHandler(NotificationTemplateCacheManager notificationTemplateCacheManager, MessengerUtils messengerUtils,
                                      NotificationModeFactory notificationModeFactory) {

        this.notificationTemplateCacheManager = notificationTemplateCacheManager;
        this.messengerUtils = messengerUtils;
        this.notificationModeFactory = notificationModeFactory;
    }

    /**
     * Existing flow (DB decides)
     */
    public Boolean triggerNotification(AbstractNotifiableData entity, NotificationUseCase notificationUseCase, String phoneNumber, String whatsAppPhoneNumber) {

        NotificationChannelDTO dto = notificationTemplateCacheManager.getByUseCase(notificationUseCase);

        if (dto==null) {
            log.warn("Notification Data not found for {}, So skipping the notification",
                     notificationUseCase);
            return false;
        }

        List<ChannelType> channels = new ArrayList<>();

        if (dto.getNotifSmsEnabled()) {
            channels.add(ChannelType.sms);
        }

        if (dto.getNotifWhatsappEnabled()) {
            channels.add(ChannelType.whatsapp);
        }

        return triggerNotificationInternal(entity,
                                           notificationUseCase,
                                           phoneNumber,
                                           whatsAppPhoneNumber,
                                           channels);
    }

    /**
     * Forcefully mention the ChannelType from the Client Code side.
     */
    public Boolean triggerNotification(AbstractNotifiableData entity, NotificationUseCase notificationUseCase, String phoneNumber, String whatsAppPhoneNumber,
                                       List<ChannelType> channels) {

        return triggerNotificationInternal(entity,
                                           notificationUseCase,
                                           phoneNumber,
                                           whatsAppPhoneNumber,
                                           channels);
    }

    /**
     * Shared implementation
     */
    private Boolean triggerNotificationInternal(AbstractNotifiableData entity, NotificationUseCase notificationUseCase, String phoneNumber, String whatsAppPhoneNumber,
                                                List<ChannelType> channels) {

        try {

            NotificationChannelDTO dto = notificationTemplateCacheManager.getByUseCase(notificationUseCase);

            if (dto==null) {
                log.warn("Notification Data not found for {}",
                         notificationUseCase);
                return false;
            }

            TemplateParamsData templateParamsData = messengerUtils.loadTemplateParams(dto.getTemplateParamsPath());

            Map<String, List<ParamAndType>> notificationModeParams = templateParamsData.getNotificationMode();

            List<NotificationMode> notificationModeList = new ArrayList<>();

            for (ChannelType channel : channels) {

                String modeKey;
                String templateIdentifier;
                String phone;
                Function<MessengerParams, NotificationMode> modeConstructor;

                if (channel==ChannelType.sms) {
                    modeKey = MessengerConstants.sms;
                    templateIdentifier = dto.getSmsTemplateId();
                    phone = phoneNumber;
                    modeConstructor = notificationModeFactory::createSms;
                } else if (channel==ChannelType.whatsapp) {
                    modeKey = MessengerConstants.whatsApp;
                    templateIdentifier = dto.getWaTemplateName();
                    phone = whatsAppPhoneNumber;
                    modeConstructor = notificationModeFactory::createWhatsapp;
                } else {
                    log.error("Channel Type is not supported for the notification {}",
                              channel.toString());
                    return false;
                }

                addNotificationMode(modeKey,
                                    templateIdentifier,
                                    phone,
                                    entity,
                                    notificationModeParams,
                                    notificationModeList,
                                    modeConstructor,
                                    notificationUseCase);
            }

            if (notificationModeList.isEmpty()) {
                log.info("No notification modes created for {}",
                         notificationUseCase);
                return false;
            }

            new NotificationManager(notificationModeList).notifyUser();

            return true;

        } catch (Exception e) {
            log.error("Error triggering notification {} | {}",
                      notificationUseCase,
                      e.toString());
            return false;
        }
    }

    private void addNotificationMode(String modeKey, String templateIdentifier, String phoneNumber, AbstractNotifiableData entity,
                                     Map<String, List<ParamAndType>> notificationModeParams, List<NotificationMode> notificationModeList,
                                     Function<MessengerParams, NotificationMode> modeConstructor, NotificationUseCase notificationUseCase) {

        if (phoneNumber==null || phoneNumber.isEmpty()) return;

        List<ParamAndType> params = notificationModeParams.getOrDefault(modeKey,
                                                                        Collections.emptyList());

        if (params.isEmpty()) {
            log.info("No params for {} mode",
                     modeKey);
            return;
        }

        if (templateIdentifier==null || templateIdentifier.isEmpty()) {
            log.info("{} template reference not found for {}",
                     modeKey,
                     notificationUseCase.name());
            return;
        }

        List<ParamAndType> updatedParams = messengerUtils.resolveParams(params,
                                                                        entity);

        MessengerParams messengerParams = new MessengerParams(phoneNumber,
                                                              templateIdentifier,
                                                              updatedParams,
                                                              notificationUseCase);

        notificationModeList.add(modeConstructor.apply(messengerParams));
    }
}