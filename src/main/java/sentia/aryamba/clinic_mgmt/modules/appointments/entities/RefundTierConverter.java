package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for RefundTier enum.
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class RefundTierConverter implements AttributeConverter<RefundTier, String> {

    @Override
    public String convertToDatabaseColumn(RefundTier tier) {
        return tier != null ? tier.name() : null;
    }

    @Override
    public RefundTier convertToEntityAttribute(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return RefundTier.valueOf(value);
    }
}
