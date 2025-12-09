package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import java.util.List;

public abstract class NotificationMessageBuilder {

    public final String templateId;

    protected NotificationMessageBuilder(String templateId) {
        this.templateId = templateId;
    }

    public abstract List<String> buildMessage(MessageTemplateData entity);
}

