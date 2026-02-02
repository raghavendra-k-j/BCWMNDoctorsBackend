package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converter for FacilityType
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class FacilityTypeConverter implements AttributeConverter<FacilityType, String> {

    @Override
    public String convertToDatabaseColumn(FacilityType type) {
        return type == null ? null : type.getValue();
    }

    @Override
    public FacilityType convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return FacilityType.fromValue(dbValue);
    }
}
