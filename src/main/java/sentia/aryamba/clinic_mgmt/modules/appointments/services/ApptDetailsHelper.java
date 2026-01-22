package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApptDetailsHelper {

    private final ApptRepo apptRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final StaffRepo staffRepo;
    private final DoctorSlotRepo slotRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptRefundRepo apptRefundRepo;
    private final ClinicalCategoryRepo clinicalCategoryRepo;
    private final ApptTypeRepo apptTypeRepo;
    private final ApptRescheduleHistoryService rescheduleHistoryService;

    /**
     * Converts a PatientEntity to an ApptPatientInfo object.
     * Populates patient ID, hospital number, name, profile picture, phone, and email.
     */
    public ApptPatientInfo toPatientInfo(PatientEntity patientEntity) {
        if (patientEntity == null) return null;
        ApptPatientInfo patientInfo = new ApptPatientInfo();
        patientInfo.setPatientId(patientEntity.getPatientId());
        patientInfo.setHospitalNo(patientEntity.getHospitalNo());
        patientInfo.setName(patientEntity.getName());
        patientInfo.setProfilePictureUrl(patientEntity.getProfilePictureUrl());
        patientInfo.setPhone(patientEntity.getPhone());
        patientInfo.setEmail(patientEntity.getEmail());
        return patientInfo;
    }

    /**
     * Converts DoctorEntity and StaffEntity to an ApptDoctorInfo object.
     * Merges doctor-specific details and general staff bio-data.
     */
    public ApptDoctorInfo toDoctorInfo(DoctorEntity doctorEntity, StaffEntity staffEntity) {
        if (doctorEntity == null && staffEntity == null) return null;
        ApptDoctorInfo doctorInfo = new ApptDoctorInfo();
        if (doctorEntity != null) doctorInfo.setDoctorId(doctorEntity.getStaffId());
        if (staffEntity != null) {
            doctorInfo.setFirstName(staffEntity.getFirstName());
            doctorInfo.setLastName(staffEntity.getLastName());
            doctorInfo.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
            doctorInfo.setShowProfilePicture(staffEntity.getShowProfilePicture());
            doctorInfo.setEmail(staffEntity.getEmail());
            doctorInfo.setPhone(staffEntity.getPhone());
        }
        if (doctorEntity != null) doctorInfo.setSpeciality(doctorEntity.getSpeciality());
        return doctorInfo;
    }

    /**
     * Converts a DoctorSlotEntity to an ApptSlotInfo object.
     * Sets slot ID, start time, and end time.
     */
    public ApptSlotInfo toSlotInfo(DoctorSlotEntity doctorSlotEntity) {
        if (doctorSlotEntity == null) return null;
        ApptSlotInfo slotInfo = new ApptSlotInfo();
        slotInfo.setSlotId(doctorSlotEntity.getSlotId());
        slotInfo.setStartsAt(doctorSlotEntity.getStartsAt());
        slotInfo.setEndsAt(doctorSlotEntity.getEndsAt());
        if (doctorSlotEntity.getHoldExpiresAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            slotInfo.setIsHoldExpired(now.isAfter(doctorSlotEntity.getHoldExpiresAt()));
            slotInfo.setHoldExpiresAt(doctorSlotEntity.getHoldExpiresAt());
        }
        return slotInfo;
    }

    /**
     * Builds payment information including refund details if available.
     * Populates payment status, amounts, reference IDs, and fetching associated refund status.
     */
    public ApptPaymentInfo buildPaymentInfo(ApptPaymentEntity apptPaymentEntity) {
        if (apptPaymentEntity == null) return null;
        ApptPaymentInfo paymentInfo = new ApptPaymentInfo();
        paymentInfo.setApptPaymentId(apptPaymentEntity.getApptPaymentId());
        paymentInfo.setApptId(apptPaymentEntity.getApptId());
        paymentInfo.setStatus(apptPaymentEntity.getStatus());
        paymentInfo.setTotalAmount(apptPaymentEntity.getTotalAmount());
        paymentInfo.setPgOrderId(apptPaymentEntity.getPgOrderId());
        paymentInfo.setUpdatedAt(apptPaymentEntity.getUpdatedAt());

        // Populate refund info if exists
        Optional<ApptRefundEntity> refundOpt = apptRefundRepo.findByApptId(apptPaymentEntity.getApptId());
        if (refundOpt.isPresent()) {
            ApptRefundEntity refundEntity = refundOpt.get();
            ApptRefundInfo refundInfo = new ApptRefundInfo();
            refundInfo.setRefundAmount(refundEntity.getFinalRefundAmount() != null ? refundEntity.getFinalRefundAmount().doubleValue() : null);
            refundInfo.setStatus(refundEntity.getStatus());
            refundInfo.setUpdatedAt(refundEntity.getUpdatedAt());
            paymentInfo.setRefundInfo(refundInfo);
        }

        return paymentInfo;
    }

    /**
     * Builds meeting details for the appointment.
     * Populates participants list with their session tokens.
     */
    public ApptMeetingDetails buildMeetingDetails(ApptMeetingEntity apptMeetingEntity) {
        if (apptMeetingEntity == null) return null;
        ApptMeetingDetails meetingDetails = new ApptMeetingDetails();
        meetingDetails.setApptMeetingId(apptMeetingEntity.getApptMeetingId());
        meetingDetails.setApptId(apptMeetingEntity.getApptId());
        // Fetch participants for this meeting
        var participants = meetingParticipantRepo.findAllByApptMeetingId(apptMeetingEntity.getApptMeetingId());
        List<MeetingParticipantInfo> participantInfoList = new ArrayList<>();
        for (MeetingParticipantEntity participantEntity : participants) {
            MeetingParticipantInfo participantInfo = new MeetingParticipantInfo();
            participantInfo.setMeetingParticipantId(participantEntity.getMeetingParticipantId());
            participantInfo.setPassword(participantEntity.getPassword());
            participantInfo.setUserType(participantEntity.getUserType());
            participantInfoList.add(participantInfo);
        }
        meetingDetails.setParticipants(participantInfoList);
        return meetingDetails;
    }

    /**
     * constructing the Appointment Type object from its ID.
     * Fetches and sets the appointment type name and ID.
     */
    public ApptType buildApptType(Long apptTypeId) {
        if (apptTypeId == null) return null;
        AppointmentTypeMasterEntity apptTypeEntity = apptTypeRepo.findById(apptTypeId).orElse(null);
        if (apptTypeEntity == null) return null;
        ApptType apptType = new ApptType();
        apptType.setApptTypeId(apptTypeEntity.getId());
        apptType.setName(apptTypeEntity.getName());
        return apptType;
    }

    /**
     * constructing the Clinical Category object from its ID.
     * Fetches and sets the clinical category name and ID.
     */
    public ClinicalCategory buildClinicalCategory(Long clinicalCategoryId) {
        if (clinicalCategoryId == null) return null;
        ClinicalCategoryEntity clinicalCategoryEntity = clinicalCategoryRepo.findById(clinicalCategoryId).orElse(null);
        if (clinicalCategoryEntity == null) return null;
        ClinicalCategory clinicalCategory = new ClinicalCategory();
        clinicalCategory.setClinicalCategoryId(clinicalCategoryEntity.getClinicalCategoryId());
        clinicalCategory.setName(clinicalCategoryEntity.getName());
        return clinicalCategory;
    }

    /**
     * Builds the Cancellation info from the appointment entity.
     * Returns cancellation reason and timestamp if the appointment is cancelled.
     */
    public ApptCancellationInfo buildCancellationInfo(ApptEntity apptEntity) {
        if (!ApptStatus.CANCELLED.equals(apptEntity.getStatus())) {
            return null;
        }
        ApptCancellationInfo cancellationInfo = new ApptCancellationInfo();
        cancellationInfo.setCancellationReason(apptEntity.getCancellationReason());
        cancellationInfo.setCanceledAt(apptEntity.getCancelledAt());
        return cancellationInfo;
    }

    /**
     * Orchestrates the construction of the full ApptDetails object.
     * Aggregates patient, doctor, slot, payment, meeting, and other related information.
     */
    public ApptDetails buildApptDetails(ApptEntity appointmentEntity) {
        if (appointmentEntity == null) return null;
        ApptDetails apptDetails = new ApptDetails();
        apptDetails.setApptId(appointmentEntity.getApptId());
        apptDetails.setApptCode(appointmentEntity.getApptCode());
        apptDetails.setStatus(appointmentEntity.getStatus());

        // Update Patient Info
        Optional<PatientEntity> patientOpt = patientRepo.findById(appointmentEntity.getPatientId());
        apptDetails.setPatientInfo(toPatientInfo(patientOpt.orElse(null)));

        // Update Doctor Info
        Optional<DoctorEntity> doctorOpt = doctorRepo.findByStaffId(appointmentEntity.getDoctorId());
        Optional<StaffEntity> staffOpt = staffRepo.findById(appointmentEntity.getDoctorId());
        apptDetails.setDoctorInfo(toDoctorInfo(doctorOpt.orElse(null), staffOpt.orElse(null)));

        apptDetails.setIsFreeAppointment(appointmentEntity.getIsFreeAppointment());

        // Update Slot Info
        Optional<DoctorSlotEntity> slotOpt = slotRepo.findById(appointmentEntity.getSlotId());
        apptDetails.setSlotInfo(toSlotInfo(slotOpt.orElse(null)));

        // Update Payment Info
        Optional<ApptPaymentEntity> paymentOpt = apptPaymentRepo.findFirstByApptId(appointmentEntity.getApptId());
        apptDetails.setPaymentInfo(buildPaymentInfo(paymentOpt.orElse(null)));

        // Update Meeting Details
        Optional<ApptMeetingEntity> meetingOpt = apptMeetingRepo.findByApptId(appointmentEntity.getApptId());
        apptDetails.setMeetingDetails(buildMeetingDetails(meetingOpt.orElse(null)));

        // Update Metadata (Consultation Mode, Category, Type, Reason, Symptoms)
        apptDetails.setConsultationMode(appointmentEntity.getConsultationMode());
        apptDetails.setClinicalCategory(buildClinicalCategory(appointmentEntity.getClinicalCategoryId()));
        apptDetails.setApptType(buildApptType(appointmentEntity.getApptTypeId()));
        apptDetails.setReason(appointmentEntity.getReason());
        apptDetails.setSymptoms(appointmentEntity.getSymptoms());

        // Update Last Reschedule Info
        apptDetails.setLastRescheduleInfo(rescheduleHistoryService.getLastRescheduleInfo(appointmentEntity.getApptId()));

        // Update Cancellation Details
        apptDetails.setCancellationInfo(buildCancellationInfo(appointmentEntity));

        return apptDetails;
    }


    public ApptDetails buildApptDetails(@NotNull Long apptId) {
        ApptEntity appointmentEntity = apptRepo.findById(apptId).orElse(null);
        return buildApptDetails(appointmentEntity);
    }
}
