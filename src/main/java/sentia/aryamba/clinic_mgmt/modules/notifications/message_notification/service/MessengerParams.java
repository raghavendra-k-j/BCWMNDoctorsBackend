package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamType;

import java.util.List;

// A class which holds all the required Data to do the API call for Notification Platform
@Slf4j
public class MessengerParams {
    final public RestTemplate restTemplate;
    final public String receiverPhoneNumber;
    final public String templateName;
    final public List<ParamAndType> params;

    public MessengerParams(String receiverPhoneNumber, String templateName, List<ParamAndType> params) {
        this.restTemplate = new RestTemplate();
        if (receiverPhoneNumber.length()==10) {
            receiverPhoneNumber = "91" + receiverPhoneNumber;
        }
        this.receiverPhoneNumber = receiverPhoneNumber;
        this.templateName = templateName;
        this.params = params;
    }

    public String getDeeplinkUrl() {
        /// first deeplink mentioned in the json will be returned.
        for (ParamAndType param : params) {
            if (param.getType()==ParamType.STATIC_URL) {
                return param.getValue();
            }
        }
        return null;
    }
}
