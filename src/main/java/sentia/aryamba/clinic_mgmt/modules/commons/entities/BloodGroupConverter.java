package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BloodGroupConverter implements AttributeConverter<BloodGroup, String> {

    @Override
    public String convertToDatabaseColumn(BloodGroup bloodGroup) {
        return bloodGroup == null ? null : bloodGroup.toJson();
    }

    @Override
    public BloodGroup convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        BloodGroup g = BloodGroup.fromValue(dbValue);
        return (g != null) ? g : BloodGroup.fromLabel(dbValue);
    }
}