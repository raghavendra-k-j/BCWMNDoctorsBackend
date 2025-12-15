package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.PaymentProperties;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.pg.models.CreatePGOrderRes;
import sentia.aryamba.clinic_mgmt.modules.pg.services.CreatePGOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;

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
    private final CreatePGOrderService pgOrderService;
    private final ApptNotificationService apptNotificationService;
    private final ApptSlotValidationService slotValidationService;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;
    private final AppMessageSource ms;
    private final DoctorRepo doctorRepo;
    private final ApptConfigHelper apptConfigHelper;
    private final PaymentProperties paymentProperties;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails createAppt(@NotNull CurrentStaff actor, @Valid CreateApptReq req) {
        log.debug("Creating appointment - patient: {}, slot: {}", req.getPatientId(), req.getSlotId());

        // Check Permissions
        staffAccessService.checkPermission(actor, Permissions.ONLINE_APPOINTMENTS_CREATE);

        // Trim all String fields
        StringTrimmer.trimAllStringsToNull(req);

        // Perform create appointment logic
        var resEither = doCreateAppt(actor, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.create_appt_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doCreateAppt(CurrentStaff actor, CreateApptReq req) {
        // Validate payment amount (must be 0 OR within min/max PG limits)
        String amountError = paymentProperties.validateAmount(req.getFee());
        if (amountError != null) {
            log.debug("Invalid payment amount: {} - {}", req.getFee(), amountError);
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.create_appt_invalid_payment_amount, amountError)));
        }

        // Determine if this is a free appointment (fee = 0)
        boolean isFreeAppointment = paymentProperties.isFreeAmount(req.getFee());

        // Validate and lock slot (PESSIMISTIC_WRITE)
        var slotResult = slotValidationService.validateAndLockSlot(req.getSlotId(), actor.getFacilityId());
        if (slotResult.isError()) {
            return ResEither.error(slotResult.getError());
        }
        DoctorSlotEntity slotEntity = slotResult.getValue();

        // Fetch Active Staff and Active Patient
        StaffEntity staffEntity = staffHelperService.findActiveByIdAndFacilityIdOrThrow(actor.getFacilityId(), slotEntity.getDoctorId());
        DoctorEntity doctorEntity = doctorRepo.findById(staffEntity.getStaffId()).orElse(null);
        if (doctorEntity == null) {
            throw new DataInConsistentException("Doctor entity not found for staff id: " + staffEntity.getStaffId());
        }
        PatientEntity patientEntity = patientHelperService.findActiveByFacilityIdAndPatientIdOrThrow(actor.getFacilityId(), req.getPatientId());

        // Check patient overlap (PESSIMISTIC_WRITE on patient's appointments)
        var overlapResult = slotValidationService.checkPatientOverlap(
                patientEntity.getPatientId(),
                slotEntity.getStartsAt(),
                slotEntity.getEndsAt(),
                null);
        if (overlapResult.isError()) {
            ApptEntity conflictAppt = overlapResult.getError();
            log.debug("Patient {} has conflict with appt {} at {}", req.getPatientId(), conflictAppt.getApptId(), conflictAppt.getStartsAt());
            return ResEither.error(HttpError.conflict(ms.get(MApptMgmt.create_appt_patient_overlap)));
        }

        // Compute hold expiry based on facility configuration
        int timeoutMinutes = apptConfigHelper.getSlotHoldTimeoutMinutes(actor.getFacilityId());
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(timeoutMinutes);
        log.debug("Hold expiry computed: {} ({} minutes timeout for facility {})", holdExpiresAt, timeoutMinutes, actor.getFacilityId());

        // Create and save appointment with hold expiry
        ApptEntity apptEntity = createApptEntity(actor, req, slotEntity, staffEntity, holdExpiresAt, isFreeAppointment);
        apptRepo.save(apptEntity);
        log.debug("Appointment created - apptId: {}, apptCode: {}, isFree: {}", 
                apptEntity.getApptId(), apptEntity.getApptCode(), isFreeAppointment);

        // Hold the slot with expiry and link to appointment
        slotValidationService.holdSlot(slotEntity, actor.getId(), holdExpiresAt, apptEntity.getApptId());

        // Payment handling: skip for free appointments
        if (isFreeAppointment) {
            log.info("Free appointment created - no payment entity or PG order for apptId: {}", apptEntity.getApptId());
        } else {
            // Create and save payment for paid appointments
            ApptPaymentEntity paymentEntity = createApptPaymentEntity(actor, apptEntity);
            apptPaymentRepo.save(paymentEntity);

            // Create PG order
            CreatePGOrderRes pgOrderRes = createPgOrder(apptEntity, paymentEntity);
            paymentEntity.setPgRefId(pgOrderRes.getOrderId());
            apptPaymentRepo.save(paymentEntity);
        }

        // Register post-commit notification
        final Long apptId = apptEntity.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.debug("Transaction committed - sending notification for apptId: {}", apptId);
                apptNotificationService.sendApptCreationNotification(apptId);
            }
        });

        // Build and return appointment details
        var apptDetails = apptDetailsHelper.buildApptDetails(apptEntity);
        return ResEither.value(apptDetails);
    }

    private CreatePGOrderRes createPgOrder(ApptEntity apptEntity, ApptPaymentEntity paymentEntity) {
        CreatePGOrderReq req = new CreatePGOrderReq();
        req.setAmount(apptEntity.getTotalAmount());
        req.setReceiptId(paymentEntity.getApptPaymentUid());
        return pgOrderService.createOrder(req);
    }

    private ApptEntity createApptEntity(CurrentStaff actor, CreateApptReq req, DoctorSlotEntity slotEntity, 
            StaffEntity staffEntity, LocalDateTime holdExpiresAt, boolean isFreeAppointment) {
        ApptEntity appt = new ApptEntity();
        appt.setApptCode(apptCodeService.generateApptCode());
        appt.setApptUid(uidService.generateUID());

        appt.setFacilityId(actor.getFacilityId());
        // TODO: Set branch id once the logic is confirmed
        // appt.setBranchId(actor.getBranchId());

        appt.setDoctorId(staffEntity.getStaffId());
        appt.setPatientId(req.getPatientId());
        appt.setSlotId(slotEntity.getSlotId());

        appt.setApptDate(slotEntity.getStartsAt().toLocalDate());
        appt.setStartsAt(slotEntity.getStartsAt());
        appt.setEndsAt(slotEntity.getEndsAt());
        appt.setStatus(ApptStatus.TENTATIVE);

        // Payment status is only set for paid appointments (when payment entity is created)
        // For free appointments, leave payment status as null since there's no payment
        if (!isFreeAppointment) {
            appt.setPaymentStatus(ApptPaymentStatus.INITIATED);
        }
        
        appt.setClinicalCategoryId(req.getClinicalCategoryId());
        appt.setConsultationMode(req.getConsultationMode());
        appt.setApptTypeId(req.getApptTypeId());
        appt.setTotalAmount(req.getFee());
        appt.setIsFreeAppointment(isFreeAppointment);

        appt.setReason(req.getReason());
        appt.setSymptoms(req.getSymptoms());
        appt.setHoldExpiresAt(holdExpiresAt);

        appt.setCreatedBy(actor.getId());
        appt.setUpdatedBy(actor.getId());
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
