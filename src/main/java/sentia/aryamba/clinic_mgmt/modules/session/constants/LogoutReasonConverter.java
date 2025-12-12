package sentia.aryamba.clinic_mgmt.modules.session.constants;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for LogoutReason enum to store as VARCHAR in the database.
 */
@Converter(autoApply = true)
public class LogoutReasonConverter implements AttributeConverter<LogoutReason, String> {

    @Override
    public String convertToDatabaseColumn(LogoutReason reason) {
        return reason == null ? null : reason.getValue();
    }

    @Override
    public LogoutReason convertToEntityAttribute(String value) {
        return LogoutReason.fromValue(value);
    }
}
