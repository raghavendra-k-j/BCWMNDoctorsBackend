package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;

/**
 * Thrown when a provided identifier has an invalid format.
 * Indicates the identifier is neither a valid email nor a valid phone number.
 */
public class InvalidIdentifierException extends AccountSetupException {

    @Getter
    private final String identifier;


    public InvalidIdentifierException(String identifier) {
        super(String.format("Invalid identifier format: '%s'. Must be a valid email or phone number.", identifier));
        this.identifier = identifier;
    }
}
