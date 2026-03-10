package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ChannelType {
    email,
    sms,
    whatsapp;

    @JsonCreator
    public static ChannelType fromValue(String value) {
        for (ChannelType type : ChannelType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid ChannelType: " + value);
    }
}
