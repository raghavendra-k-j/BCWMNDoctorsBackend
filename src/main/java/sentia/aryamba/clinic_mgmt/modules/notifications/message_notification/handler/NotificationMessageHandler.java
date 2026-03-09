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

    public NotificationMessageHandler(NotificationTemplateCacheManager notificationTemplateCacheManager, MessengerUtils messengerUtils, NotificationModeFactory notificationModeFactory) {

        this.notificationTemplateCacheManager = notificationTemplateCacheManager;
        this.messengerUtils = messengerUtils;
        this.notificationModeFactory = notificationModeFactory;
    }

    /**
     * Triggers notification to the given phone number based on the specified use case.
     *
     * @param entity              Data object containing template values, must extend MessageTemplateData
     * @param notificationUseCase Enum representing the notification use case defined in NotificationChannelMaster table
     * @param phoneNumber         Recipient phone number (10 or 12 digits)
     */
    public Boolean triggerNotification(AbstractNotifiableData entity, NotificationUseCase notificationUseCase, String phoneNumber, String whatsAppPhoneNumber) {

        try {
            /// Get record from NTCM table using the useCase Name
            NotificationChannelDTO notificationChannelDto = notificationTemplateCacheManager.getByUseCase(notificationUseCase);
            if (notificationChannelDto == null) {
                log.warn("Notification Data is not found for useCase {}", notificationUseCase);
                return false;
            }

            if ((phoneNumber == null || phoneNumber.isEmpty()) && (whatsAppPhoneNumber == null || whatsAppPhoneNumber.isEmpty())) {
                log.info("PhoneNumber was not available to send Notification");
                return false;
            }

            List<NotificationMode> notificationModeList = new ArrayList<>();

            /// From getTemplateParamsPath, will retrieve the
            TemplateParamsData templateParamsData = messengerUtils.loadTemplateParams(notificationChannelDto.getTemplateParamsPath());
            Map<String, List<ParamAndType>> notificationModeParams = templateParamsData.getNotificationMode();
            // WhatsApp
            if (whatsAppPhoneNumber != null && !whatsAppPhoneNumber.isEmpty()) {
                addNotificationModeIfEnabled(notificationChannelDto.getNotifWhatsappEnabled(), MessengerConstants.whatsApp, notificationChannelDto.getWaTemplateName(), whatsAppPhoneNumber, entity, notificationModeParams, notificationModeList, notificationModeFactory::createWhatsapp, notificationUseCase);
            }

            //SMS
            addNotificationModeIfEnabled(notificationChannelDto.getNotifSmsEnabled(), MessengerConstants.sms, notificationChannelDto.getSmsTemplateId(), phoneNumber, entity, notificationModeParams, notificationModeList, notificationModeFactory::createSms, notificationUseCase);


            NotificationManager manager = new NotificationManager(notificationModeList);
            if (notificationModeList.isEmpty()) {
                log.info("No Platform was enabled for the Notification for {}", notificationUseCase.name());
                return false;
            }
            manager.notifyUser();
            return  true;
        } catch (Exception e) {
            log.error("Error when triggering Notification for UseCase {} | Exception {}", notificationUseCase.name(), e.toString());
            return false;
        }
    }

    /**
     * Adds a notification mode to the list if it is enabled and has valid parameters.
     *
     * @param isEnabled              Flag indicating whether the notification mode is enabled
     * @param modeKey                Key representing the notification mode (e.g., SMS, WhatsApp) from the MessengerConstants
     * @param templateIdentifier     Template ID or name which is Unique Identifier used for the notification
     * @param phoneNumber            Recipient phone number
     * @param entity                 Data object containing template values which will be referred based on the templates/*.json files
     * @param notificationModeParams Map containing parameters for different notification modes
     * @param notificationModeList   List where the constructed notification mode will be added
     * @param modeConstructor        Function to create the specific NotificationMode instance
     */
    private void addNotificationModeIfEnabled(boolean isEnabled, String modeKey, String templateIdentifier, String phoneNumber, AbstractNotifiableData entity, Map<String, List<ParamAndType>> notificationModeParams, List<NotificationMode> notificationModeList, Function<MessengerParams, NotificationMode> modeConstructor, NotificationUseCase notificationUseCase) {

        if (!isEnabled) return;

        List<ParamAndType> params = notificationModeParams.getOrDefault(modeKey, Collections.emptyList());

        if (params.isEmpty()) {
            log.info("There are no params for {} Mode", modeKey);
            return;
        }
        if (templateIdentifier == null || templateIdentifier.isEmpty()) {
            log.info("{} template Reference is not found for {}", modeKey.toUpperCase(), notificationUseCase.name());
            return;
        }

        List<ParamAndType> updatedParams = messengerUtils.resolveParams(params, entity);

        MessengerParams messengerParams = new MessengerParams(phoneNumber, templateIdentifier, updatedParams, notificationUseCase);

        notificationModeList.add(modeConstructor.apply(messengerParams));
    }

}