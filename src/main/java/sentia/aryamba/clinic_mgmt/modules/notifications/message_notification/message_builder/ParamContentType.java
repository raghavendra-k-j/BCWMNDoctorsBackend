package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ParamContentType {
    TEXT,
    URL,
    BUTTON,
    MEDIA_IMAGE,
    MEDIA_DOCUMENT,
    MEDIA_VIDEO;

    @JsonCreator
    public static ParamContentType fromValue(String value) {
        return ParamContentType.valueOf(value.toUpperCase());
    }
}
