package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CreateApptService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final StaffAccessService staffAccessService;
    private final ApptCodeService apptCodeService;
    private final UIDService uidService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final DoctorSlotRepo slotRepo;
    private final DoctorRepo doctorRepo;
    private final AppMessageSource ms;

    @Transactional
    public ApptDetails createAppt(@NotNull CurrentStaff actor, @Valid CreateApptReq req) {
        // TODO: Permission Checks
        staffAccessService.ensureAuthorized(actor);

        // Find the Doctor Slot and ensure it's available
        var slotEntity = slotRepo.findById(req.getSlotId()).orElseThrow();
        var doctorEntity = doctorRepo.findById(slotEntity.getDoctorId()).orElseThrow();

        // Create Appointment Entity
        ApptEntity apptEntity = createApptEntity(actor, req, doctorEntity);
        apptRepo.save(apptEntity);

        // Create Appointment Payment Entity
        ApptPaymentEntity apptPaymentEntity = createApptPaymentEntity(actor, apptEntity);
        apptPaymentRepo.save(apptPaymentEntity);

        // TODO: Create Order in Payment Gateway

        // TODO: Return Appointment Details
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    // Creates the appointment entity
    private ApptEntity createApptEntity(CurrentStaff actor, CreateApptReq req, DoctorEntity doctorEntity) {
        ApptEntity appt = new ApptEntity();
        appt.setApptCode(apptCodeService.generateApptCode());
        appt.setApptUid(uidService.generateUID());
        appt.setDoctorId(doctorEntity.getStaffId());
        appt.setPatientId(req.getPatientId());
        appt.setSlotId(req.getSlotId());
        appt.setStatus(ApptStatus.DRAFT);
        appt.setTotalAmount(new BigDecimal(100));
        appt.setConsultationType(req.getConsultationType());
        appt.setReason(req.getReason());
        appt.setSymptoms(req.getSymptoms());
        appt.setCreatedBy(actor.getId());
        return appt;
    }

    private ApptPaymentEntity createApptPaymentEntity(CurrentStaff actor, ApptEntity apptEntity) {
        ApptPaymentEntity apptPayment = new ApptPaymentEntity();
        apptPayment.setApptPaymentUid(uidService.generateUID());
        apptPayment.setApptId(apptEntity.getApptId());
        apptPayment.setStatus(ApptPaymentStatus.INITIATED);
        apptPayment.setTotalAmount(apptEntity.getTotalAmount());
        apptPayment.setCreatedBy(actor.getId());
        return apptPayment;
    }


}
