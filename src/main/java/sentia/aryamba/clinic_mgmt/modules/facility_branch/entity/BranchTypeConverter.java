package sentia.aryamba.clinic_mgmt.modules.facility_branch.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Type of facility branch - Clinic or Hospital
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class BranchTypeConverter implements AttributeConverter<BranchType, String> {

    @Override
    public String convertToDatabaseColumn(BranchType type) {
        return type == null ? null : type.getValue();
    }

    @Override
    public BranchType convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        BranchType s = BranchType.fromValue(dbValue);
        return (s != null) ? s : BranchType.fromValue(dbValue);
    }
}
