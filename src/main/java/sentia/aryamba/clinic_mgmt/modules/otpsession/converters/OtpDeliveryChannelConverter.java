package sentia.aryamba.clinic_mgmt.modules.otpsession.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;

/**
 * JPA attribute converter for OtpDeliveryChannel enum
 */
@Converter(autoApply = true)
public class OtpDeliveryChannelConverter implements AttributeConverter<OtpDeliveryChannel, String> {
    @Override
    public String convertToDatabaseColumn(OtpDeliveryChannel channel) {
        return channel != null ? channel.getValue() : null;
    }

    @Override
    public OtpDeliveryChannel convertToEntityAttribute(String value) {
        return OtpDeliveryChannel.fromValue(value);
    }
}