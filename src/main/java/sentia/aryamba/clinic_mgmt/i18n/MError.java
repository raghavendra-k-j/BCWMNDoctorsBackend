package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MError implements Msg {

    //region Common Field Validation Errors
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
    field_already_exists("Field: {0} already exists."),
    field_invalid_format("Field: {0} has an invalid format."),
    validation_failed("Validation failed."),
    //endregion

    //region Common File Upload Errors
    upload_file_file_required("Please select a file to upload."),
    upload_file_file_size_exceeded("File is too large ({0}). Maximum size is {1}."),
    upload_file_file_extension_not_allowed("Invalid file type ({0}). Allowed types: {1}."),
    upload_file_file_save_failed("Couldn't save file due to a server error."),
    //endregion

    resource_not_found_title("Resource Not Found"),
    resource_not_found_details("The requested resource({0}) with id({1}) was not found."),

    //#region Common Invalid Request Errors
    invalid_request_reasoned_detail("Invalid request. Reason: {0}."),

    //#region Common Forbidden Errors
    forbidden("You do not have permission to perform this action."),
    //#endregion
    ;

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
