package sentia.aryamba.clinic_mgmt.modules.appointment.exception;

// ------------------ Facility Not Found ------------------
public  class AppointmentNotFoundException extends AppoinmentException {
    public AppointmentNotFoundException(Integer facilityId) {
        super("Facility not found with ID: " + facilityId);
    }

    public AppointmentNotFoundException(String facilityname) {
        super("Facility not found with ID: " + facilityname);
    }
}