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
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PaymentConfigService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGOrderReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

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
    private final PGOrderService pgOrderService;
    private final ApptSlotMgmtHelper apptSlotMgmtHelper;
    private final AppMessageSource ms;
    private final ApptHelper apptHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final PaymentConfigService paymentConfigService;
    private final AmtUtils amtUtils;
    private final DateTimeUtils dateTimeUtils;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final ApptCreatedEventService apptCreatedEventService;

    /**
     * Handles the creation of a new appointment.
     * READ_COMMITTED isolation is used to prevent dirty reads during slot validation and appointment creation.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails createAppt(@NotNull CurrentStaff actor, @Valid CreateApptReq req) {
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
        // Validate Amount
        HttpError amountError = validateAmount(req);
        if (amountError != null) {
            return ResEither.error(amountError);
        }

        // Validate Consultation Mode
        if (!req.getConsultationMode().equals(ConsultationMode.ONLINE)) {
            throw new UnsupportedOperationException("Only online appointments related logic is implemented");
        }

        // Determine if appointment is free
        boolean isFreeAppt = req.getTotalAmount().compareTo(BigDecimal.ZERO) == 0;
        LocalDateTime now = LocalDateTime.now();

        // Validate and lock slot
        var slotEither = apptSlotMgmtHelper.validateAndLockSlot(actor.getFacilityId(), req.getSlotId(), now, false);
        if (slotEither.isError()) {
            return ResEither.error(slotEither.getError());
        }
        DoctorSlotEntity slotEntity = slotEither.getValue();

        // Validate doctor is active
        var doctorEither = apptHelper.getActiveDoctor(actor.getFacilityId(), slotEntity.getDoctorId());
        if (doctorEither.isError()) {
            return ResEither.error(doctorEither.getError());
        }
        StaffEntity staffEntity = doctorEither.getValue();

        // Validate patient is active
        var patientEither = apptHelper.getActivePatient(actor.getFacilityId(), req.getPatientId());
        if (patientEither.isError()) {
            return ResEither.error(patientEither.getError());
        }
        PatientEntity patientEntity = patientEither.getValue();

        // Check overlapping appointments for patient
        var overlappingAppt = apptSlotMgmtHelper.checkPatientOverlap(patientEntity.getPatientId(), slotEntity.getStartsAt(), slotEntity.getEndsAt(), null);
        if (overlappingAppt != null) {
            String formattedStart = dateTimeUtils.fmtDateTime(overlappingAppt.getStartsAt());
            String formattedEnd = dateTimeUtils.fmtTime(overlappingAppt.getEndsAt());
            return ResEither.error(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
        }

        // Compute hold expiry
        int timeoutMinutes = apptConfigHelper.getSlotHoldDurationMinutes(actor.getFacilityId());
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(timeoutMinutes);

        // Create and save appointment
        ApptEntity apptEntity = createApptEntity(actor, req, slotEntity, staffEntity, holdExpiresAt, isFreeAppt);
        apptRepo.save(apptEntity);

        // Hold the slot
        apptSlotMgmtHelper.holdSlot(slotEntity, actor.getId(), holdExpiresAt, apptEntity.getApptId());

        // Payment processing for paid appointments
        if (!isFreeAppt) {
            // Create and save payment entity for paid appointments
            ApptPaymentEntity paymentEntity = createApptPaymentEntity(actor, apptEntity);
            apptPaymentRepo.save(paymentEntity);

            // Update appointment with payment id
            apptEntity.setPaymentId(paymentEntity.getApptPaymentId());
            apptRepo.save(apptEntity);

            // Create PG order
            PGOrder pgOrder = createPgOrder(apptEntity, paymentEntity);

            // Update payment entity with PG order details
            paymentEntity.setPgOrderId(pgOrder.getPgOrderId());
            apptPaymentRepo.save(paymentEntity);
        } else {
            // For free appointments, directly confirm the appointment
            apptConfirmationHelper.confirmAppt(actor, apptEntity, slotEntity, now);
        }

        // Register post-commit event to handle asynchronous tasks
        final Long apptId = apptEntity.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptCreatedEventService.handle(apptId);
            }
        });

        // Build and return appointment details
        var apptDetails = apptDetailsHelper.buildApptDetails(apptEntity);
        return ResEither.value(apptDetails);
    }

    //#region Validation Helpers
    private HttpError validateAmount(CreateApptReq req) {
        BigDecimal amount = req.getTotalAmount();

        // Amount cannot be null or negative
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            return HttpError.badRequest(ms.get(MError.field_invalid, "totalAmount", req.getTotalAmount()));
        }

        // Zero amount is valid for free appointments and no validation needed
        if (req.getTotalAmount().compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        // Non-zero amounts must be validated against PG limits
        BigDecimal minPgAmount = paymentConfigService.getApptMinPgAmt();
        BigDecimal maxPgAmount = paymentConfigService.getApptMaxPgAmt();
        if (amount.compareTo(minPgAmount) < 0 || amount.compareTo(maxPgAmount) > 0) {
            return HttpError.badRequest(ms.get(MApptMgmt.create_appt_amount_not_within_pg_limits, amtUtils.fmtAmountWithSymbol(minPgAmount), amtUtils.fmtAmountWithSymbol(maxPgAmount)));
        }

        // TODO: Add facility-specific payment amount validations if needed

        return null;
    }
    //#endregion


    //#region Payment Gateway Helpers
    private PGOrder createPgOrder(ApptEntity apptEntity, ApptPaymentEntity paymentEntity) {
        Map<String, String> notes = new HashMap<>();
        notes.put("appointmentId", apptEntity.getApptId().toString());
        notes.put("appointmentPaymentId", paymentEntity.getApptPaymentId().toString());
        
        CreatePGOrderReq req = CreatePGOrderReq.builder()
                .amount(apptEntity.getTotalAmount())
                .receiptId(paymentEntity.getApptPaymentUid())
                .notes(notes)
                .build();
        return pgOrderService.createOrder(apptEntity.getFacilityId(), req);
    }
    //#endregion


    //#region Entity Creation Helpers
    private ApptEntity createApptEntity(CurrentStaff actor, CreateApptReq req, DoctorSlotEntity slotEntity, StaffEntity staffEntity, LocalDateTime holdExpiresAt, boolean isFreeAppt) {
        ApptEntity appt = new ApptEntity();

        // Core Identifiers
        appt.setFacilityId(actor.getFacilityId());
        //TODO: Update branch id also after branch logic confirmation
        appt.setPatientId(req.getPatientId());
        appt.setDoctorId(staffEntity.getStaffId());
        appt.setSlotId(slotEntity.getSlotId());

        // Generated Codes and UIDs
        appt.setApptCode(apptCodeService.generateApptCode());

        // Appointment Timing and Status
        appt.setApptDate(slotEntity.getStartsAt().toLocalDate());
        appt.setStartsAt(slotEntity.getStartsAt());
        appt.setEndsAt(slotEntity.getEndsAt());
        appt.setStatus(ApptStatus.TENTATIVE);

        // Initial Payment Details
        appt.setTotalAmount(req.getTotalAmount());
        appt.setIsFreeAppointment(isFreeAppt);

        // Mode, Appt Type, Clinical Category, Reason, Symptoms
        appt.setConsultationMode(req.getConsultationMode());
        appt.setClinicalCategoryId(req.getClinicalCategoryId());
        appt.setApptTypeId(req.getApptTypeId());
        appt.setReason(req.getReason());
        appt.setSymptoms(req.getSymptoms());

        // Hold Expiry
        appt.setHoldExpiresAt(holdExpiresAt);

        appt.setCreatedBy(actor.getId());
        appt.setUpdatedBy(actor.getId());
        return appt;
    }

    private ApptPaymentEntity createApptPaymentEntity(CurrentStaff actor, ApptEntity apptEntity) {
        ApptPaymentEntity apptPayment = new ApptPaymentEntity();
        apptPayment.setApptId(apptEntity.getApptId());
        apptPayment.setApptPaymentUid(uidService.generateUID());
        apptPayment.setStatus(ApptPaymentStatus.PENDING);
        apptPayment.setTotalAmount(apptEntity.getTotalAmount());
        apptPayment.setCreatedBy(actor.getId());
        return apptPayment;
    }
    //#endregion
}
