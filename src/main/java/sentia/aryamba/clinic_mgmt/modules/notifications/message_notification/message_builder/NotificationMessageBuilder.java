package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import java.util.List;

public abstract class NotificationMessageBuilder {

    public final String templateName;

    protected NotificationMessageBuilder(String templateName) {
        this.templateName = templateName;
    }

    public abstract List<String> buildMessage(MessageTemplateData entity);
}

