package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converter to persist UserType enum as String in the database.
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class UserTypeConverter implements AttributeConverter<UserType, String> {

    @Override
    public String convertToDatabaseColumn(UserType userType) {
        return userType == null ? null : userType.getValue();
    }

    @Override
    public UserType convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return UserType.fromValue(dbValue);
    }
}
