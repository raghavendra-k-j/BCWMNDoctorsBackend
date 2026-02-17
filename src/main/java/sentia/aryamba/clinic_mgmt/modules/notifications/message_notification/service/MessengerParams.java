package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamContentType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;

import java.util.List;

// A class which holds all the required Data to do the API call for Notification Platform
@Slf4j
public class MessengerParams {

    private final RestTemplate restTemplate;
    private final String receiverPhoneNumber;
    private final String templateName;
    private final List<ParamAndType> params;
    private final NotificationUseCase notificationUseCase;

    public String getReceiverPhoneNumber() {
        return receiverPhoneNumber;
    }

    public String getTemplateName() {
        return templateName;
    }

    public List<ParamAndType> getParams() {
        return params;
    }

    public NotificationUseCase getNotificationUseCase() {
        return notificationUseCase;
    }

    public RestTemplate getRestTemplate() {
        return restTemplate;
    }

    public MessengerParams(String receiverPhoneNumber, String templateName, List<ParamAndType> params, NotificationUseCase notificationUseCase) {

        this.restTemplate = new RestTemplate();

        // Normalize Indian numbers
        if (receiverPhoneNumber.length()==10) {
            receiverPhoneNumber = "91" + receiverPhoneNumber;
        }

        this.receiverPhoneNumber = receiverPhoneNumber;
        this.templateName = templateName;
        this.params = params;
        this.notificationUseCase = notificationUseCase;
    }

    // =====================================================
    // BODY PARAMETERS
    // Destination is decided by varType = "text"
    // Source (entity/static) is decided by varRef
    // =====================================================
    public List<ParamAndType> getBodyParams() {
        return params.stream().toList();
    }

    // =====================================================
    // BUTTON PARAMETERS (WhatsApp URL button)
    // Destination is decided by varType = "button"
    // Value may come from ENTITY or STATIC
    // =====================================================
    public boolean hasButton() {
        return params.stream().anyMatch(p -> "button".equalsIgnoreCase(p.getVarType().name()));
    }

    public String getButtonValue() {
        return params.stream().filter(p -> "button".equalsIgnoreCase(p.getVarType().name())).map(ParamAndType::getVarValue).findFirst().orElse(null);
    }

    // =====================================================
    // HEADER MEDIA (optional, still driven by varRef)
    // Media is a special WhatsApp concept
    // =====================================================
    public boolean hasHeaderMedia() {
        return params.stream().anyMatch(
                p -> p.getVarType()==ParamContentType.MEDIA_DOCUMENT || p.getVarType()==ParamContentType.MEDIA_IMAGE || p.getVarType()==ParamContentType.MEDIA_VIDEO);
    }

    public String getMediaType() {
        return params.stream()
                     .filter(p -> p.getVarType()==ParamContentType.MEDIA_DOCUMENT || p.getVarType()==ParamContentType.MEDIA_IMAGE || p.getVarType()==ParamContentType.MEDIA_VIDEO)
                     .map(p -> {
                         if (p.getVarType()==ParamContentType.MEDIA_DOCUMENT) return "document";
                         if (p.getVarType()==ParamContentType.MEDIA_IMAGE) return "image";
                         return "video";
                     }).findFirst().orElse(null);
    }

    public String getMediaLink() {
        return params.stream()
                     .filter(p -> p.getVarType()==ParamContentType.MEDIA_DOCUMENT || p.getVarType()==ParamContentType.MEDIA_IMAGE || p.getVarType()==ParamContentType.MEDIA_VIDEO)
                     .map(ParamAndType::getVarValue).findFirst().orElse(null);
    }

    // Used only for document headers
    public String getMediaFileName() {
        return params.stream().filter(p -> p.getVarType()==ParamContentType.MEDIA_DOCUMENT).map(ParamAndType::getVarDesc).findFirst().orElse(null);
    }

    // =====================================================
    // EXISTING METHOD (KEEP FOR BACKWARD COMPATIBILITY)
    // Still valid for SMS / Email / generic deeplinks
    // =====================================================
    public String getDeeplinkUrl() {
        /// first deeplink mentioned in the json will be returned.
        for (ParamAndType param : params) {
            if (param.getVarRef()==ParamType.STATIC_URL) {
                return param.getVarValue();
            }
        }
        return null;
    }
}
