package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDoctorInfo;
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
}
