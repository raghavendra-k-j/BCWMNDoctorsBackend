package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GenderConverter implements AttributeConverter<Gender, String> {

    @Override
    public String convertToDatabaseColumn(Gender gender) {
        return gender == null ? null : gender.label();
    }

    @Override
    public Gender convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        Gender g = Gender.fromLabel(dbValue);
        return (g != null) ? g : Gender.fromValue(dbValue);
    }
}