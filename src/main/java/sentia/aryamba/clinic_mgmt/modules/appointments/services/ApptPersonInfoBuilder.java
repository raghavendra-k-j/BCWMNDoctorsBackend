package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDoctorInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPatientInfo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

/**
 * Service responsible for building person-related information for appointments.
 * Extracted to break circular dependency between ApptDetailsHelper and ApptRescheduleHistoryService.
 */
@Service
@RequiredArgsConstructor
public class ApptPersonInfoBuilder {

    private final DoctorRepo doctorRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    /**
     * Converts DoctorEntity and StaffEntity to an ApptDoctorInfo object.
     * Merges doctor-specific details and general staff bio-data.
     * Code Review: PENDING
     */
    public ApptDoctorInfo toDoctorInfo(DoctorEntity doctorEntity, StaffEntity staffEntity) {
        if (doctorEntity == null && staffEntity == null) return null;
        ApptDoctorInfo doctorInfo = new ApptDoctorInfo();
        if (doctorEntity != null) doctorInfo.setDoctorId(doctorEntity.getStaffId());
        if (staffEntity != null) {
            doctorInfo.setSalutation(staffEntity.getSalutation());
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
     * Builds ApptDoctorInfo from a doctor ID.
     * Fetches both DoctorEntity and StaffEntity and converts them to ApptDoctorInfo.
     * Code Review: PENDING
     */
    public ApptDoctorInfo buildApptDoctorInfo(Long doctorId) {
        if (doctorId == null) return null;
        Optional<DoctorEntity> doctorOpt = doctorRepo.findByStaffId(doctorId);
        Optional<StaffEntity> staffOpt = staffRepo.findById(doctorId);
        return toDoctorInfo(doctorOpt.orElse(null), staffOpt.orElse(null));
    }

    /**
     * Builds appointment patient info DTO from patient ID.
     * Code Review: COMPLETED
     */
    public ApptPatientInfo buildAndAssertPatientInfo(@NotNull String patientId) {
        PatientEntity patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
        return buildApptPatientInfo(patient);
    }

    /**
     * Builds appointment patient info DTO from patient entity.
     */
    public ApptPatientInfo buildApptPatientInfo(@NotNull PatientEntity patient) {
        ApptPatientInfo patientInfo = new ApptPatientInfo();
        patientInfo.setPatientId(patient.getPatientId());
        patientInfo.setHospitalNo(patient.getHospitalNo());
        patientInfo.setSalutation(patient.getSalutation());
        patientInfo.setName(patient.getName());
        patientInfo.setProfilePictureUrl(patient.getProfilePictureUrl());
        patientInfo.setPhone(patient.getPhone());
        patientInfo.setEmail(patient.getEmail());
        return patientInfo;
    }

    /**
     * Builds appointment patient info DTO from patient ID, throwing if not found.
     */
    public ApptPatientInfo buildApptPatientInfo(@NotNull String patientId) {
        PatientEntity patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
        return buildApptPatientInfo(patient);
    }


    /**
     * Builds appointment doctor info DTO from doctor ID.
     * Code Review: COMPLETED
     */
    public ApptDoctorInfo buildAndAssertDoctorInfo(@NotNull Long doctorId) {
        StaffEntity staff = staffRepo.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Staff not found with ID: " + doctorId));
        DoctorEntity doctor = doctorRepo.findByStaffId(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with Staff ID: " + doctorId));
        return buildDoctorInfo(staff, doctor);
    }

    /**
     * Builds appointment doctor info DTO from staff and doctor entities.
     * Code Review: COMPLETED
     */
    public ApptDoctorInfo buildDoctorInfo(@NotNull StaffEntity staff, @NotNull DoctorEntity doctor) {
        ApptDoctorInfo doctorInfo = new ApptDoctorInfo();
        doctorInfo.setDoctorId(staff.getStaffId());
        doctorInfo.setFirstName(staff.getFirstName());
        doctorInfo.setLastName(staff.getLastName());
        doctorInfo.setProfilePictureUrl(staff.getProfilePictureUrl());
        doctorInfo.setShowProfilePicture(staff.getShowProfilePicture());
        doctorInfo.setEmail(staff.getEmail());
        doctorInfo.setPhone(staff.getPhone());
        doctorInfo.setSpeciality(doctor.getSpeciality());
        return doctorInfo;
    }


}
