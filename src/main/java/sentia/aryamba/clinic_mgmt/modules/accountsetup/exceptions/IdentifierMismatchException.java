package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when a provided identifier doesn't match the entity's identifier during primary verification init.
 * Primary verification identifier is fixed at account setup creation and cannot be changed.
 */
public class IdentifierMismatchException extends AccountSetupException {

    public IdentifierMismatchException() {
        super("Identifier mismatch. Primary verification identifier cannot be changed");
    }
}
