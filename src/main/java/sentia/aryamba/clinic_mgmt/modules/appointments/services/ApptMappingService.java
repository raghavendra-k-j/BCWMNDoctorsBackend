package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDoctorInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPatientInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPaymentInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptSlotInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApptMappingService {

    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final StaffRepo staffRepo;
    private final DoctorSlotRepo slotRepo;
    private final ApptPaymentRepo apptPaymentRepo;

    public ApptPatientInfo toPatientInfo(PatientEntity e) {
        if (e == null) return null;
        ApptPatientInfo info = new ApptPatientInfo();
        info.setPatientId(e.getPatientId());
        info.setHospitalNo(e.getHospitalNo());
        info.setName(e.getName());
        info.setProfilePictureUrl(e.getProfilePictureUrl());
        info.setPhone(e.getPhone());
        info.setEmail(e.getEmail());
        return info;
    }

    public ApptDoctorInfo toDoctorInfo(DoctorEntity d, StaffEntity s) {
        if (d == null && s == null) return null;
        ApptDoctorInfo info = new ApptDoctorInfo();
        if (d != null) info.setDoctorId(d.getStaffId());
        if (s != null) {
            info.setFirstName(s.getFirstName());
            info.setLastName(s.getLastName());
            info.setProfilePictureUrl(s.getProfilePictureUrl());
            info.setShowProfilePicture(s.getShowProfilePicture());
            info.setEmail(s.getEmail());
            info.setPhone(s.getPhone());
        }
        if (d != null) info.setSpeciality(d.getSpeciality());
        return info;
    }

    public ApptSlotInfo toSlotInfo(DoctorSlotEntity e) {
        if (e == null) return null;
        ApptSlotInfo info = new ApptSlotInfo();
        info.setSlotId(e.getSlotId());
        info.setStartsAt(e.getStartsAt());
        info.setEndsAt(e.getEndsAt());
        return info;
    }

    public ApptPaymentInfo toPaymentInfo(ApptPaymentEntity e) {
        if (e == null) return null;
        ApptPaymentInfo info = new ApptPaymentInfo();
        info.setApptPaymentId(e.getApptPaymentId());
        info.setApptPaymentUid(e.getApptPaymentUid());
        info.setApptId(e.getApptId());
        info.setStatus(e.getStatus());
        info.setTotalAmount(e.getTotalAmount());
        info.setPgRefId(e.getPgRefId());
        return info;
    }

    public ApptDetails toApptDetails(ApptEntity appt) {
        if (appt == null) return null;
        ApptDetails details = new ApptDetails();
        details.setApptId(appt.getApptId());
        details.setApptCode(appt.getApptCode());
        details.setApptUid(appt.getApptUid());
        details.setStatus(appt.getStatus());
        Optional<PatientEntity> patientOpt = patientRepo.findById(appt.getPatientId());
        details.setPatientInfo(toPatientInfo(patientOpt.orElse(null)));
        Optional<DoctorEntity> doctorOpt = doctorRepo.findByStaffId(appt.getDoctorId());
        Optional<StaffEntity> staffOpt = staffRepo.findById(appt.getDoctorId());
        details.setDoctorInfo(toDoctorInfo(doctorOpt.orElse(null), staffOpt.orElse(null)));
        Optional<DoctorSlotEntity> slotOpt = slotRepo.findById(appt.getSlotId());
        details.setSlotInfo(toSlotInfo(slotOpt.orElse(null)));
        Optional<ApptPaymentEntity> paymentOpt = apptPaymentRepo.findFirstByApptId(appt.getApptId());
        details.setPaymentInfo(toPaymentInfo(paymentOpt.orElse(null)));
        details.setConsultationType(appt.getConsultationType());
        details.setReason(appt.getReason());
        details.setSymptoms(appt.getSymptoms());
        return details;
    }
}
