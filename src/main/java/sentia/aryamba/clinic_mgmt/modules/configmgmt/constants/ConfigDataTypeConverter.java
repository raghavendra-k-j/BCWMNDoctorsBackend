package sentia.aryamba.clinic_mgmt.modules.configmgmt.constants;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for ConfigDataType enum to store as VARCHAR in the database.
 */
@Converter(autoApply = true)
public class ConfigDataTypeConverter implements AttributeConverter<ConfigDataType, String> {

    @Override
    public String convertToDatabaseColumn(ConfigDataType dataType) {
        return dataType == null ? null : dataType.name();
    }

    @Override
    public ConfigDataType convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ConfigDataType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
