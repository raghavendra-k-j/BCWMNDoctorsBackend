package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MError implements Msg {

    field_required("Field: {0} is required."),
    fields_required("Fields: {0} are required."),
    field_invalid("Field: {0} is invalid."),
    field_invalid_reasoned("Field: {0} is invalid. Reason: {1}."),
    fields_invalid_reasoned("Fields: {0} are invalid. Reason: {1}."),
    fields_invalid("Fields: {0} are invalid."),
    field_length_exceeded("Field: {0} exceeds maximum length of {1}."),
    field_length_too_short("Field: {0} is shorter than minimum length of {1}."),
    field_length_range_invalid("Field: {0} length must be between {1} and {2}."),
    field_not_allowed_to_update("Field: {0} is not allowed to be updated."),
    field_invalid_format("Field: {0} has an invalid format."),
    validation_failed("Validation failed."),;

    public static final String PREFIX = "error.";

    @Getter
    private final String value;

    MError(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
