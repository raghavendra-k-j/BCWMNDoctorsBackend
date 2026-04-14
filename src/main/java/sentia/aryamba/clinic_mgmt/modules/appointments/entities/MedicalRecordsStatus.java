package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

/**
 * Represents the medical records upload status of an appointment
 */
public enum MedicalRecordsStatus {

    /**
     * No medical records are required — the patient indicated during booking
     * that they have no records to upload, and none have been uploaded.
     */
    NO,

    /**
     * Medical records have been uploaded, regardless of what was indicated during booking.
     */
    UPLOADED,

    /**
     * Medical records are expected but not yet uploaded — the patient indicated
     * during booking that they have records to upload, but none have been submitted.
     */
    PENDING
}