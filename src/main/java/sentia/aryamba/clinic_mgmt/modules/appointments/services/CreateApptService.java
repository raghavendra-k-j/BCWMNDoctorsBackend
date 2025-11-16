package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderRes;
import sentia.aryamba.clinic_mgmt.modules.pg.services.CreatePGOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorFeeEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorFeeRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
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
    private final DoctorFeeRepo doctorFeeRepo;
    private final StaffConfig staffConfig;
    private final CreatePGOrderService pgOrderService;
    private final ApptNotificationService apptNotificationService;
    private final AppMessageSource ms;

    @Transactional
    public ApptDetails createAppt(@NotNull CurrentStaff actor, @Valid CreateApptReq req) {
        // TODO: Permission Checks
        staffAccessService.ensureAuthorized(actor);

        // Find the Doctor Slot and ensure it's available
        var slotEntity = slotRepo.findById(req.getSlotId()).orElseThrow();
        var doctorEntity = doctorRepo.findById(slotEntity.getDoctorId()).orElseThrow();

        // Find and validate the Doctor Fee
        var feeEntity = doctorFeeRepo.findByFeeIdAndDoctorIdAndIsActiveTrue(req.getFeeId(), doctorEntity.getStaffId())
                .orElseThrow(() -> new RuntimeException("Invalid or inactive fee for the doctor"));

        // If fee is custom, ensure client provided a custom fee amount and it is within allowed range
        if (Boolean.TRUE.equals(feeEntity.getIsCustom())) {
            if (req.getCustomFeeAmount() == null) {
                throw HttpException.badRequest(ms.get(MError.field_required, "customFeeAmount"));
            }
            BigDecimal min = feeEntity.getMinAmount();
            BigDecimal max = feeEntity.getMaxAmount();
            if (min == null) min = staffConfig.getMinFeeAmount();
            if (max == null) max = staffConfig.getMaxFeeAmount();
            if (req.getCustomFeeAmount().compareTo(min) < 0 || req.getCustomFeeAmount().compareTo(max) > 0) {
                throw HttpException.badRequest(ms.get(MError.field_invalid, "customFeeAmount must be between " + min + " and " + max));
            }
        } else {
            // Non-custom fee should not have a custom amount
            if (req.getCustomFeeAmount() != null) {
                throw HttpException.badRequest(ms.get(MError.field_invalid, "customFeeAmount can only be specified for custom fees"));
            }
        }

        // Create Appointment Entity
        ApptEntity apptEntity = createApptEntity(actor, req, doctorEntity, feeEntity);
        apptRepo.save(apptEntity);

        // Create Appointment Payment Entity
        ApptPaymentEntity apptPaymentEntity = createApptPaymentEntity(actor, apptEntity);
        apptPaymentRepo.save(apptPaymentEntity);

        CreatePGOrderRes pgOrderRes = createPgOrder(apptEntity, apptPaymentEntity);

        // Update Payment Entity with PG Order Details
        apptPaymentEntity.setPgRefId(pgOrderRes.getOrderId());
        apptPaymentRepo.save(apptPaymentEntity);

        Long apptId = apptEntity.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationService.sendApptCreationNotification(apptId);
            }
        });

        // TODO: Return Appointment Details
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    private CreatePGOrderRes createPgOrder(ApptEntity apptEntity, ApptPaymentEntity paymentEntity) {
        CreatePGOrderReq req = new CreatePGOrderReq();
        req.setAmount(apptEntity.getTotalAmount());
        req.setReceiptId(paymentEntity.getApptPaymentUid());
        return pgOrderService.createPGOrder(req);
    }

    // Creates the appointment entity
    private ApptEntity createApptEntity(CurrentStaff actor, CreateApptReq req, DoctorEntity doctorEntity, DoctorFeeEntity feeEntity) {
        ApptEntity appt = new ApptEntity();
        appt.setApptCode(apptCodeService.generateApptCode());
        appt.setApptUid(uidService.generateUID());
        appt.setDoctorId(doctorEntity.getStaffId());
        appt.setPatientId(req.getPatientId());
        appt.setSlotId(req.getSlotId());
        appt.setStatus(ApptStatus.DRAFT);
        java.math.BigDecimal totalAmount = feeEntity.getIsCustom() != null && feeEntity.getIsCustom() ? req.getCustomFeeAmount() : feeEntity.getAmount();
        appt.setTotalAmount(totalAmount);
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
