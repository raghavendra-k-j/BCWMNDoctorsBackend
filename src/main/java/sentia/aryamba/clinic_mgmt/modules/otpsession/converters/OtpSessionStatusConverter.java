package sentia.aryamba.clinic_mgmt.modules.otpsession.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;

/**
 * JPA attribute converter for OtpSessionStatus enum
 */
@Converter(autoApply = true)
public class OtpSessionStatusConverter implements AttributeConverter<OtpSessionStatus, String> {
    @Override
    public String convertToDatabaseColumn(OtpSessionStatus status) {
        return status != null ? status.getValue() : null;
    }

    @Override
    public OtpSessionStatus convertToEntityAttribute(String value) {
        return OtpSessionStatus.fromValue(value);
    }
}