package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class ApptDetailsHelper {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final DoctorSlotRepo slotRepo;


    public ApptDetails buildApptDetails(ApptEntity apptEntity) {
        ApptDetails apptDetails = new ApptDetails();

        // Basic Info
        apptDetails.setApptId(apptEntity.getApptId());
        apptDetails.setApptCode(apptEntity.getApptCode());
        apptDetails.setApptUid(apptEntity.getApptUid());
        apptDetails.setStatus(apptEntity.getStatus());

        // Patient
        PatientEntity patientEntity = patientRepo.findById(apptEntity.getPatientId()).orElseThrow();
        apptDetails.setPatientInfo(buildApptPatientInfo(patientEntity));

        // Doctor
        StaffEntity staffEntity = staffRepo.findById(apptEntity.getDoctorId()).orElseThrow();
        DoctorEntity doctorEntity = doctorRepo.findById(apptEntity.getDoctorId()).orElseThrow();
        apptDetails.setDoctorInfo(buildApptDoctorInfo(staffEntity, doctorEntity));

        // Slot Info
        DoctorSlotEntity slotEntity = slotRepo.findById(apptEntity.getSlotId()).orElseThrow();
        apptDetails.setSlotInfo(buildSlotInfo(slotEntity));

        // Additional Info
        apptDetails.setConsultationType(apptEntity.getConsultationType());
        apptDetails.setReason(apptEntity.getReason());
        apptDetails.setSymptoms(apptEntity.getSymptoms());

        // Payment Info
        ApptPaymentEntity paymentEntity = apptPaymentRepo.findById(apptEntity.getApptId()).orElseThrow();
        apptDetails.setPaymentInfo(buildApptPaymentInfo(paymentEntity));

        return apptDetails;
    }

    public ApptPatientInfo buildApptPatientInfo(PatientEntity patientEntity) {
        ApptPatientInfo patientInfo = new ApptPatientInfo();
        patientInfo.setPatientId(patientEntity.getPatientId());
        patientInfo.setHospitalNo(patientEntity.getHospitalNo());
        patientInfo.setName(patientEntity.getName());
        patientInfo.setProfilePictureUrl(patientEntity.getProfilePictureUrl());
        patientInfo.setPhone(patientEntity.getPhone());
        patientInfo.setEmail(patientEntity.getEmail());
        return patientInfo;
    }

    public ApptDoctorInfo buildApptDoctorInfo(StaffEntity staffEntity, DoctorEntity doctorEntity) {
        ApptDoctorInfo doctorInfo = new ApptDoctorInfo();
        doctorInfo.setDoctorId(staffEntity.getStaffId());
        doctorInfo.setFirstName(staffEntity.getFirstName());
        doctorInfo.setLastName(staffEntity.getLastName());
        doctorInfo.setProfilePictureUrl(staffEntity.getProfilePictureUrl());
        doctorInfo.setShowProfilePicture(staffEntity.getShowProfilePicture());
        doctorInfo.setEmail(staffEntity.getEmail());
        doctorInfo.setPhone(staffEntity.getPhone());
        doctorInfo.setSpeciality(doctorEntity.getSpeciality());
        return doctorInfo;
    }

    public ApptSlotInfo buildSlotInfo(DoctorSlotEntity slotEntity) {
        ApptSlotInfo slotInfo = new ApptSlotInfo();
        slotInfo.setSlotId(slotEntity.getSlotId());
        slotInfo.setStartsAt(slotEntity.getStartsAt());
        slotInfo.setEndsAt(slotEntity.getEndsAt());
        return slotInfo;
    }

    public ApptPaymentInfo buildApptPaymentInfo(ApptPaymentEntity paymentEntity) {
        ApptPaymentInfo paymentInfo = new ApptPaymentInfo();
        paymentInfo.setApptPaymentId(paymentEntity.getApptPaymentId());
        paymentInfo.setApptPaymentUid(paymentEntity.getApptPaymentUid());
        paymentInfo.setApptId(paymentEntity.getApptId());
        paymentInfo.setStatus(paymentEntity.getStatus());
        paymentInfo.setTotalAmount(paymentEntity.getTotalAmount());
        paymentInfo.setPgRefId(paymentEntity.getPgRefId());
        return paymentInfo;
    }


}

