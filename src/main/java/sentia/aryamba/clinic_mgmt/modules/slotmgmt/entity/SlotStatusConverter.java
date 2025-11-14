package sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SlotStatusConverter implements AttributeConverter<SlotStatus, String> {

    @Override
    public String convertToDatabaseColumn(SlotStatus status) {
        return status == null ? null : status.toJson();
    }

    @Override
    public SlotStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return SlotStatus.fromValueOrLabel(dbValue);
    }
}
