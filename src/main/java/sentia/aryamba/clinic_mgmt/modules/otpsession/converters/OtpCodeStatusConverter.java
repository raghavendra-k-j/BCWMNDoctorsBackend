package sentia.aryamba.clinic_mgmt.modules.otpsession.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpCodeStatus;

/**
 * JPA attribute converter for OtpCodeStatus enum
 */
@Converter(autoApply = true)
public class OtpCodeStatusConverter implements AttributeConverter<OtpCodeStatus, String> {
    @Override
    public String convertToDatabaseColumn(OtpCodeStatus status) {
        return status != null ? status.getValue() : null;
    }

    @Override
    public OtpCodeStatus convertToEntityAttribute(String value) {
        return OtpCodeStatus.fromValue(value);
    }
}