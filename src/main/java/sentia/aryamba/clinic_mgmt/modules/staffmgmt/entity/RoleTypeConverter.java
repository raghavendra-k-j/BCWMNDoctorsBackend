package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoleTypeConverter implements AttributeConverter<RoleType, String> {

    @Override
    public String convertToDatabaseColumn(RoleType roleType) {
        if (roleType == null) {
            return null;
        }
        return roleType.value();
    }

    @Override
    public RoleType convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return RoleType.requireFromValue(value);
    }
}
