package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

// DO NOT MODIFY
// A Pojo Class, convert from the templates/*.json file to Java Object.
@Getter
@NoArgsConstructor
public class TemplateParamsData {
    private String templateCode;
    private String templateName;
    private String contentWa;
    private String contentSms;
    private Map<String, List<ParamAndType>> notificationMode;
}