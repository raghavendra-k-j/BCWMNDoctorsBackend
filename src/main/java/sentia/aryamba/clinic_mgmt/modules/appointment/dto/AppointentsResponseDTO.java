package sentia.aryamba.clinic_mgmt.modules.appointment.dto;

import sentia.aryamba.clinic_mgmt.modules.appointment.entity.Appointments;

public class AppointentsResponseDTO {

    // Entity → DTO
    public static AppointmentsDTO toDTO(Appointments appointments) {
        if (appointments == null) return null;

        AppointmentsDTO dto = new AppointmentsDTO();
        dto.setId(appointments.getId());
        dto.setFacilityId(appointments.getFacilityId());
        dto.setBranchId(appointments.getBranchId());
        dto.setAppointmentCode(appointments.getAppointmentCode());
        dto.setPatientId(appointments.getPatientId());
        dto.setDoctorId(appointments.getDoctorId());
        dto.setSlotId(appointments.getSlotId());
        dto.setAppointmentDate(appointments.getAppointmentDate());
        dto.setAppointmentStart(appointments.getAppointmentStart());
        dto.setAppointmentEnd(appointments.getAppointmentEnd());
        dto.setConsultationType(appointments.getConsultationType());
        dto.setAppointmentStatus(appointments.getAppointmentStatus());
        dto.setReasonForVisit(appointments.getReasonForVisit());

        dto.setFeeCollected(appointments.getFeeCollected());
        dto.setDiscount(appointments.getDiscount());
        dto.setPaymentStatus(appointments.getPaymentStatus());
        dto.setPaymentReference(appointments.getPaymentReference());
        dto.setMeetingLink(appointments.getMeetingLink());

        dto.setMeetingId(appointments.getMeetingId());
        dto.setAccessToken(appointments.getAccessToken());
        dto.setMeetingExpiry(appointments.getMeetingExpiry());
        dto.setNotes(appointments.getNotes());
        dto.setIsActive(appointments.getIsActive());

        dto.setCreatedBy(appointments.getCreatedBy());
        dto.setCreatedDate(appointments.getCreatedDate());
        dto.setUpdatedBy(appointments.getUpdatedBy());
        dto.setUpdatedDate(appointments.getUpdatedDate());

        return dto;
    }


    // DTO → Entity
    public static Appointments toEntity(AppointmentsDTO apointments, boolean isCreate) {
        if (apointments == null) return null;

        Appointments dto = new Appointments();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            dto.setId(apointments.getId());
        }else
            dto.setId(null);


        dto.setId(apointments.getId());
        dto.setFacilityId(apointments.getFacilityId());
        dto.setBranchId(apointments.getBranchId());
        dto.setAppointmentCode(apointments.getAppointmentCode());
        dto.setPatientId(apointments.getPatientId());
        dto.setDoctorId(apointments.getDoctorId());
        dto.setSlotId(apointments.getSlotId());
        dto.setAppointmentDate(apointments.getAppointmentDate());
        dto.setAppointmentStart(apointments.getAppointmentStart());
        dto.setAppointmentEnd(apointments.getAppointmentEnd());
        dto.setConsultationType(apointments.getConsultationType());
        dto.setAppointmentStatus(apointments.getAppointmentStatus());
        dto.setReasonForVisit(apointments.getReasonForVisit());

        dto.setFeeCollected(apointments.getFeeCollected());
        dto.setDiscount(apointments.getDiscount());
        dto.setPaymentStatus(apointments.getPaymentStatus());
        dto.setPaymentReference(apointments.getPaymentReference());
        dto.setMeetingLink(apointments.getMeetingLink());

        dto.setMeetingId(apointments.getMeetingId());
        dto.setAccessToken(apointments.getAccessToken());
        dto.setMeetingExpiry(apointments.getMeetingExpiry());
        dto.setNotes(apointments.getNotes());
        dto.setIsActive(apointments.getIsActive());

        dto.setCreatedBy(apointments.getCreatedBy());
        dto.setCreatedDate(apointments.getCreatedDate());
        dto.setUpdatedBy(apointments.getUpdatedBy());
        dto.setUpdatedDate(apointments.getUpdatedDate());

        return dto;
    }

}
