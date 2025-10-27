package sentia.aryamba.clinic_mgmt.modules.doctor_availability.exception;


public class DoctorAvailabilityException extends RuntimeException {

    private final String errorCode;

    public DoctorAvailabilityException(String message) {
        super(message);
        this.errorCode = "DOCTOR_AVAILABILITY_ERROR";
    }

    public DoctorAvailabilityException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}