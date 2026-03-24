package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Base exception for doctor profile setup errors during account setup.
 */
public class DoctorProfileSetupException extends AccountSetupException {
    public DoctorProfileSetupException(String message) {
        super(message);
    }
}
