package sentia.aryamba.clinic_mgmt.modules.accountsetup.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;

@Converter(autoApply = true)
public class VerificationModeConverter implements AttributeConverter<VerificationMode, String> {
    @Override
    public String convertToDatabaseColumn(VerificationMode mode) {
        return mode != null ? mode.name() : null;
    }

    @Override
    public VerificationMode convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return VerificationMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
