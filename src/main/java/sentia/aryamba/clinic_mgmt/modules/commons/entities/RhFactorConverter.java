package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RhFactorConverter implements AttributeConverter<RhFactor, String> {

    @Override
    public String convertToDatabaseColumn(RhFactor rhFactor) {
        return rhFactor == null ? null : rhFactor.toJson();
    }

    @Override
    public RhFactor convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        RhFactor r = RhFactor.fromValue(dbValue);
        return (r != null) ? r : RhFactor.fromLabel(dbValue);
    }
}
