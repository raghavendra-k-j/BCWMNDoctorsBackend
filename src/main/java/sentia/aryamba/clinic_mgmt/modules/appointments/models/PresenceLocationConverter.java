package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converter to persist PresenceLocation enum as String in the database.
 */
@Converter(autoApply = true)
public class PresenceLocationConverter implements AttributeConverter<PresenceLocation, String> {

    @Override
    public String convertToDatabaseColumn(PresenceLocation presenceLocation) {
        return presenceLocation == null ? null : presenceLocation.getValue();
    }

    @Override
    public PresenceLocation convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return PresenceLocation.fromValue(dbValue);
    }
}
