package sentia.aryamba.clinic_mgmt.modules.doctor_availability.exception;

import sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions.AppValidationException;

public class DoctorAvailabilityNotFoundException extends AppValidationException {
    public DoctorAvailabilityNotFoundException(String message) {
        super(message);
    }
}