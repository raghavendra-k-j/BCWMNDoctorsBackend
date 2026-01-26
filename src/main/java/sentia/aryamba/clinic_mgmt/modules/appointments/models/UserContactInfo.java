package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Dto for representing user contact information]
 * Usually used for transferring data to notification services.
 * <p>
 * Code Review: COMPLETED
 */
public record UserContactInfo(
        String email,
        String phone,
        String whatsAppNo
) {
}