package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApptDetailsHelper {

    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final StaffRepo staffRepo;
    private final DoctorSlotRepo slotRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptMeetingRepo apptMeetingRepo;

    public ApptPatientInfo toPatientInfo(PatientEntity patientEntity) {
        if (patientEntity == null)
            return null;
        ApptPatientInfo patientInfo = new ApptPatientInfo();
        patientInfo.setPatientId(patientEntity.getPatientId());
        patientInfo.setHospitalNo(patientEntity.getHospitalNo());
        patientInfo.setName(patientEntity.getName());
        patientInfo.setProfilePictureUrl(patientEntity.getProfilePictureUrl());
        patientInfo.setPhone(patientEntity.getPhone());
        patientInfo.setEmail(patientEntity.getEmail());
        return patientInfo;
    }

    public ApptDoctorInfo toDoctorInfo(DoctorEntity doctorEntity, StaffEntity staffEntity) {
        if (doctorEntity == null && staffEntity == null)
            return null;
        ApptDoctorInfo doctorInfo = new ApptDoctorInfo();
        if (doctorEntity != null)
            doctorInfo.setDoctorId(doctorEntity.getStaffId());
        if (staffEntity != null) {
            doctorInfo.setFirstName(staffEntity.getFirstName());
            doctorInfo.setLastName(staffEntity.getLastName());
            doctorInfo.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
            doctorInfo.setShowProfilePicture(staffEntity.getShowProfilePicture());
            doctorInfo.setEmail(staffEntity.getEmail());
            doctorInfo.setPhone(staffEntity.getPhone());
        }
        if (doctorEntity != null)
            doctorInfo.setSpeciality(doctorEntity.getSpeciality());
        return doctorInfo;
    }

    public ApptSlotInfo toSlotInfo(DoctorSlotEntity doctorSlotEntity) {
        if (doctorSlotEntity == null)
            return null;
        ApptSlotInfo slotInfo = new ApptSlotInfo();
        slotInfo.setSlotId(doctorSlotEntity.getSlotId());
        slotInfo.setStartsAt(doctorSlotEntity.getStartsAt());
        slotInfo.setEndsAt(doctorSlotEntity.getEndsAt());
        return slotInfo;
    }

    public ApptPaymentInfo buildPaymentInfo(ApptPaymentEntity apptPaymentEntity) {
        if (apptPaymentEntity == null)
            return null;
        ApptPaymentInfo paymentInfo = new ApptPaymentInfo();
        paymentInfo.setApptPaymentId(apptPaymentEntity.getApptPaymentId());
        paymentInfo.setApptPaymentUid(apptPaymentEntity.getApptPaymentUid());
        paymentInfo.setApptId(apptPaymentEntity.getApptId());
        paymentInfo.setStatus(apptPaymentEntity.getStatus());
        paymentInfo.setTotalAmount(apptPaymentEntity.getTotalAmount());
        paymentInfo.setPgRefId(apptPaymentEntity.getPgRefId());
        return paymentInfo;
    }

    public ApptMeetingDetails buildMeetingDetails(ApptMeetingEntity apptMeetingEntity) {
        if (apptMeetingEntity == null) return null;
        ApptMeetingDetails meetingDetails = new ApptMeetingDetails();
        meetingDetails.setApptMeetingId(apptMeetingEntity.getApptMeetingId());
        meetingDetails.setApptId(apptMeetingEntity.getApptId());
        meetingDetails.setDoctorLink(apptMeetingEntity.getDoctorLink());
        meetingDetails.setCoHostLink(apptMeetingEntity.getCoHostLink());
        meetingDetails.setPatientLink(apptMeetingEntity.getPatientLink());
        meetingDetails.setCoParticipantLink(apptMeetingEntity.getCoParticipantLink());
        return meetingDetails;
    }

    public ApptDetails buildApptDetails(ApptEntity appointmentEntity) {
        if (appointmentEntity == null) return null;
        ApptDetails apptDetails = new ApptDetails();
        apptDetails.setApptId(appointmentEntity.getApptId());
        apptDetails.setApptCode(appointmentEntity.getApptCode());
        apptDetails.setApptUid(appointmentEntity.getApptUid());
        apptDetails.setStatus(appointmentEntity.getStatus());

        Optional<PatientEntity> patientOpt = patientRepo.findById(appointmentEntity.getPatientId());
        apptDetails.setPatientInfo(toPatientInfo(patientOpt.orElse(null)));

        Optional<DoctorEntity> doctorOpt = doctorRepo.findByStaffId(appointmentEntity.getDoctorId());
        Optional<StaffEntity> staffOpt = staffRepo.findById(appointmentEntity.getDoctorId());
        apptDetails.setDoctorInfo(toDoctorInfo(doctorOpt.orElse(null), staffOpt.orElse(null)));

        Optional<DoctorSlotEntity> slotOpt = slotRepo.findById(appointmentEntity.getSlotId());
        apptDetails.setSlotInfo(toSlotInfo(slotOpt.orElse(null)));

        Optional<ApptPaymentEntity> paymentOpt = apptPaymentRepo.findFirstByApptId(appointmentEntity.getApptId());
        apptDetails.setPaymentInfo(buildPaymentInfo(paymentOpt.orElse(null)));

        Optional<ApptMeetingEntity> meetingOpt = apptMeetingRepo.findFirstByApptId(appointmentEntity.getApptId());
        apptDetails.setMeetingDetails(buildMeetingDetails(meetingOpt.orElse(null)));

        apptDetails.setConsultationType(appointmentEntity.getConsultationType());
        apptDetails.setReason(appointmentEntity.getReason());
        apptDetails.setSymptoms(appointmentEntity.getSymptoms());

        return apptDetails;
    }
}
