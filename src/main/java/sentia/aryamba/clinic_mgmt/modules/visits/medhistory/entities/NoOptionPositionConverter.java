package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;


/*
Code Review: COMPLETED
*/
@Converter(autoApply = true)
public class NoOptionPositionConverter implements AttributeConverter<NoOptionPosition, String> {

    @Override
    public String convertToDatabaseColumn(NoOptionPosition attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public NoOptionPosition convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }
        try {
            return NoOptionPosition.valueOf(dbData.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}