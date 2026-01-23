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
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.BranchHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePgOrderReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for creating new appointments. Supports both staff and patient actors.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CreateApptService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final StaffAccessService staffAccessService;
    private final ApptCodeService apptCodeService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final PgOrderService pgOrderService;
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final AppMessageSource ms;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final ApptConfigHelper apptConfigHelper;
    private final AppApptConfig appApptConfig;
    private final AppAmtUtils appAmtUtils;
    private final DateTimeUtils dateTimeUtils;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final BranchHelperService branchHelperService;
    private final FacilityHelper facilityHelper;
    private final ApptNotificationSender apptNotificationSender;
    private final ApptIdGenerator apptIdGenerator;


    //#region Public Entry Point

    /**
     * Handles the creation of a new appointment.
     * READ_COMMITTED isolation is used to prevent dirty reads during slot validation and appointment creation.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails createAppt(@NotNull CurrentActor actor, @NotNull @Valid CreateApptReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Access & PatientId validation
        validateAccessAndResolvePatient(actor, req);

        // Basic request validations
        validateConsultationMode(req, actor.getFacilityId());
        validateAmount(req);


        LocalDateTime now = LocalDateTime.now();

        // Acquire resources and validate entities
        SlotDto slotDto = validateSlotAndEntities(actor, req);

        // Fetch facility and branch (fetch-once pattern)
        FacilityEntity facilityEntity = facilityHelper.getActiveFacilityOrThrow(actor.getFacilityId());
        BranchEntity branchEntity = req.getBranchId() != null ? branchHelperService.getActiveBranchOrThrow(actor.getFacilityId(), req.getBranchId()) : null;

        // Persist appointment and hold the slot
        ApptEntity apptEntity = createApptEntity(actor, req, slotDto);
        apptRepo.save(apptEntity);
        appSlotBookingHelper.holdSlot(slotDto.slotEntity(), slotDto.holdExpiresAt(), apptEntity.getApptId(), now, actor.getType(), actor.getId());

        // Handle payment or free confirmation
        ProcessPaymentResult paymentResult = processPaymentOrConfirmation(actor, apptEntity, slotDto.slotEntity(), slotDto.staffEntity(), slotDto.patientEntity());

        // Build event dto with all fetched data
        final ApptCreatedEventDto eventDto = new ApptCreatedEventDto(actor, slotDto.staffEntity(), slotDto.patientEntity(), slotDto.slotEntity(), branchEntity, facilityEntity, apptEntity, paymentResult.paymentEntity(), paymentResult.meetingDto());

        // Register post-commit callback for sending notifications
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                handleApptCreatedEvent(apptEntity.getApptId(), eventDto);
            }
        });

        // Return details
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    //#endregion


    //#region Authorization and PatientId Resolution

    /**
     * Validates access permissions and resolves the patient ID based on the actor type.
     */
    private void validateAccessAndResolvePatient(CurrentActor actor, CreateApptReq req) {
        if (actor.getType().isStaff()) {
            // Permission
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CREATE);

            // PatientId Required
            if (req.getPatientId() == null) {
                throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_required, "patientId")));
            }
            return;
        }

        if (actor.getType().isPatient()) {
            // Feature Enabled
            boolean selfBookingEnabled = apptConfigHelper.isPatientSelfBookingEnabled(actor.getFacilityId());
            if (!selfBookingEnabled) {
                throw failCreateAppt(HttpError.forbidden(ms.get(MApptMgmt.create_appt_self_booking_disabled_detail)));
            }

            // Resolve/Validate PatientId
            Long actorPatientId = actor.getId();
            if (req.getPatientId() == null) {
                req.setPatientId(actorPatientId.toString());
            } else if (!req.getPatientId().equals(actorPatientId)) {
                throw failCreateAppt(HttpError.forbidden(ms.get(MApptMgmt.create_appt_self_booking_patient_mismatch_detail)));
            }
            return;
        }

        // Unknown actor type
        throw new IllegalStateException("Unsupported actor type: " + actor.getType());
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Validates that consultation mode is provided and supported.
     * If mode is not ONLINE, validates that branch ID is provided and valid for the facility.
     */
    private void validateConsultationMode(CreateApptReq req, Long facilityId) {
        if (req.getConsultationMode() == null) {
            throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_required, "consultationMode")));
        }

        // If not ONLINE, branchId is mandatory and must belong to the facility
        if (!ConsultationMode.ONLINE.equals(req.getConsultationMode())) {
            if (req.getBranchId() == null) {
                throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_required, "branchId")));
            }
            branchHelperService.checkBranchActiveOrThrow(facilityId, req.getBranchId());
        }
    }

    /**
     * Validates the appointment amount ensuring its non-negative and within payment gateway limits.
     */
    private void validateAmount(CreateApptReq req) {
        BigDecimal amount = req.getTotalAmount();

        // Amount cannot be null or negative
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_invalid, "totalAmount", req.getTotalAmount())));
        }

        // Zero amount is valid for free appointments
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        // Non-zero amounts must be validated against PG limits
        BigDecimal minPgAmount = appApptConfig.getApptMinPgAmt();
        BigDecimal maxPgAmount = appApptConfig.getApptMaxPgAmt();
        if (amount.compareTo(minPgAmount) < 0 || amount.compareTo(maxPgAmount) > 0) {
            throw failCreateAppt(HttpError.badRequest(ms.get(MApptMgmt.create_appt_amount_not_within_pg_limits, appAmtUtils.fmtAmountWithSymbol(minPgAmount), appAmtUtils.fmtAmountWithSymbol(maxPgAmount))));
        }
    }

    /**
     * Validates and acquires slot, doctor, patient entities and checks for overlaps.
     */
    private SlotDto validateSlotAndEntities(CurrentActor actor, CreateApptReq req) {
        LocalDateTime now = LocalDateTime.now();
        boolean isFreeAppt = req.getTotalAmount().compareTo(BigDecimal.ZERO) == 0;

        // Validate and lock slot
        var slotEither = appSlotBookingHelper.validateAndLockSlot(actor.getFacilityId(), req.getSlotId(), now, false);
        if (slotEither.isError()) {
            throw failCreateAppt(slotEither.getError());
        }
        DoctorSlotEntity slotEntity = slotEither.getValue();

        // Validate doctor is active
        var doctorEither = staffHelperService.getActiveDoctor(actor.getFacilityId(), slotEntity.getDoctorId());
        if (doctorEither.isError()) {
            throw failCreateAppt(doctorEither.getError());
        }
        StaffEntity staffEntity = doctorEither.getValue();

        // Validate patient is active
        var patientEither = patientHelperService.getActivePatient(actor.getFacilityId(), req.getPatientId());
        if (patientEither.isError()) {
            throw failCreateAppt(patientEither.getError());
        }
        PatientEntity patientEntity = patientEither.getValue();

        // Check overlapping appointments for patient
        var overlappingAppt = appSlotBookingHelper.checkPatientOverlap(patientEntity.getPatientId(), slotEntity.getStartsAt(), slotEntity.getEndsAt(), null);
        if (overlappingAppt != null) {
            String formattedStart = dateTimeUtils.fmtDateTime(overlappingAppt.getStartsAt());
            String formattedEnd = dateTimeUtils.fmtTime(overlappingAppt.getEndsAt());
            throw failCreateAppt(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
        }

        // Compute hold expiry
        int timeoutMinutes = apptConfigHelper.getSlotHoldDurationMinutes(actor.getFacilityId());
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(timeoutMinutes);

        return new SlotDto(slotEntity, staffEntity, patientEntity, holdExpiresAt, isFreeAppt);
    }

    //#endregion


    //#region Payment Processing

    /**
     * Handles payment entity creation for paid appointments or confirms free appointments.
     *
     * @return ProcessPaymentResult containing either:
     * - paymentEntity (for paid appointments, meetingDto is null)
     * - meetingDto (for free appointments, paymentEntity is null)
     */
    private ProcessPaymentResult processPaymentOrConfirmation(CurrentActor actor, ApptEntity apptEntity, DoctorSlotEntity slotEntity, StaffEntity staffEntity, PatientEntity patientEntity) {
        if (apptEntity.getIsFreeAppointment()) {
            // Free appointment - directly confirm and get meeting result
            ApptConfirmResultDto apptConfirmResultDto = apptConfirmationHelper.persistFreeConfirmation(
                    apptEntity,
                    slotEntity,
                    staffEntity,
                    patientEntity,
                    LocalDateTime.now(),
                    actor.getType(),
                    actor.getId()
            );
            return new ProcessPaymentResult(null, apptConfirmResultDto.getApptMeetingDto());
        } else {
            // Paid appointment - create payment entity and PG order (no meeting yet)
            ApptPaymentEntity paymentEntity = createApptPaymentEntity(actor, apptEntity);
            apptPaymentRepo.save(paymentEntity);

            // Link payment to appointment
            apptEntity.setApptPaymentId(paymentEntity.getApptPaymentId());
            apptRepo.save(apptEntity);

            // Create PG order
            PgOrder pgOrder = createPgOrder(apptEntity, paymentEntity);

            // Update payment entity with PG order details
            paymentEntity.setPgOrderId(pgOrder.getPgOrderId());
            apptPaymentRepo.save(paymentEntity);

            return new ProcessPaymentResult(paymentEntity, null);
        }
    }


    /**
     * Creates a payment gateway order for the appointment.
     */
    private PgOrder createPgOrder(ApptEntity apptEntity, ApptPaymentEntity paymentEntity) {
        Map<String, String> notes = new HashMap<>();
        notes.put(AppApptConfig.APPT_PG_APPT_ID_KEY, apptEntity.getApptId().toString());
        notes.put(AppApptConfig.APPT_PG_PAYMENT_ID_KEY, paymentEntity.getApptPaymentId().toString());
        CreatePgOrderReq req = new CreatePgOrderReq();
        req.setAmount(apptEntity.getTotalAmount());
        req.setReceiptId(paymentEntity.getReceiptId());
        req.setNotes(notes);
        return pgOrderService.createOrder(apptEntity.getFacilityId(), req);
    }

    //#endregion


    //#region Entity Creation Helpers

    /**
     * Constructs and initializes a new appointment entity from the request and context.
     */
    private ApptEntity createApptEntity(CurrentActor actor, CreateApptReq req, SlotDto slotDto) {
        ApptEntity appt = new ApptEntity();
        appt.setApptId(apptIdGenerator.generateUniqueApptId());

        // Core Identifiers
        appt.setFacilityId(actor.getFacilityId());
        appt.setBranchId(req.getBranchId());
        appt.setPatientId(req.getPatientId());
        appt.setDoctorId(slotDto.staffEntity().getStaffId());
        appt.setSlotId(slotDto.slotEntity().getSlotId());

        // Generated Codes
        appt.setApptCode(apptCodeService.generateApptCode());

        // Appointment Timing and Status
        appt.setApptDate(slotDto.slotEntity().getStartsAt().toLocalDate());
        appt.setStartsAt(slotDto.slotEntity().getStartsAt());
        appt.setEndsAt(slotDto.slotEntity().getEndsAt());
        appt.setStatus(ApptStatus.TENTATIVE);

        // Payment Details
        appt.setTotalAmount(req.getTotalAmount());
        appt.setIsFreeAppointment(slotDto.isFreeAppt());

        // Mode, Type, Category, Reason, Symptoms
        appt.setConsultationMode(req.getConsultationMode());
        appt.setClinicalCategoryId(req.getClinicalCategoryId());
        appt.setApptTypeId(req.getApptTypeId());
        appt.setReason(req.getReason());
        appt.setSymptoms(req.getSymptoms());

        // Has Records to Upload
        appt.setHasRecordsToUpload(req.getHasRecordsToUpload());

        // Hold Expiry
        appt.setHoldExpiresAt(slotDto.holdExpiresAt());

        // Audit fields
        appt.setCreatedBy(actor.getId());
        appt.setCreatedByUserType(actor.getType());
        appt.setUpdatedBy(actor.getId());;
        appt.setUpdatedByUserType(actor.getType());
        return appt;
    }

    /**
     * Creates an initial payment entity record for the appointment in PENDING status.
     */
    private ApptPaymentEntity createApptPaymentEntity(CurrentActor actor, ApptEntity apptEntity) {
        ApptPaymentEntity apptPayment = new ApptPaymentEntity();
        apptPayment.setApptPaymentId(apptIdGenerator.generateUniquePaymentId());
        
        apptPayment.setApptId(apptEntity.getApptId());
        apptPayment.setStatus(ApptPaymentStatus.PENDING);
        apptPayment.setTotalAmount(apptEntity.getTotalAmount());
        apptPayment.setIsPaymentReceived(false);
        apptPayment.setIsPaymentReceivedPostCancel(false);

        apptPayment.setCreatedBy(actor.getId());
        apptPayment.setCreatedByUserType(actor.getType());

        apptPayment.setUpdatedBy(actor.getId());;
        apptPayment.setUpdatedByUserType(actor.getType());

        return apptPayment;
    }

    //#endregion


    //#region Post-Commit Event Handling

    /**
     * Handles post-commit tasks for newly created appointments.
     * Sends appropriate notification based on appointment status.
     */
    private void handleApptCreatedEvent(Long apptId, ApptCreatedEventDto eventDto) {
        try {
            ApptNotificationDto notificationDto = buildNotificationDto(eventDto);
            if (ApptStatus.CONFIRMED.equals(eventDto.apptEntity().getStatus())) {
                apptNotificationSender.sendConfirmedNotification(notificationDto);
            } else {
                apptNotificationSender.sendCreatedNotification(notificationDto);
            }
        } catch (Exception e) {
            log.error("Failed to trigger notification for apptId: {}", apptId, e);
        }
    }

    private ApptNotificationDto buildNotificationDto(ApptCreatedEventDto event) {
        ApptEntity appt = event.apptEntity();
        PatientEntity patient = event.patientEntity();
        StaffEntity doctor = event.staffEntity();
        FacilityEntity facility = event.facilityEntity();
        BranchEntity branch = event.branchEntity();
        ApptPaymentEntity payment = event.apptPaymentEntity();

        UserContactInfo patientContact = new UserContactInfo(
                patient.getEmail(),
                patient.getPhone(),
                patient.getResolvedWhatsappNo()
        );

        String branchAddress = null;
        if (branch != null) {
            // Simple address composition
            branchAddress = String.format("%s, %s - %s",
                    branch.getAddressLine1(),
                    branch.getCity(),
                    branch.getPincode());
        }

        return new ApptNotificationDto(
                appt.getApptId(),
                appt.getApptCode(),
                appt.getStartsAt(),
                appt.getEndsAt(),
                appt.getHoldExpiresAt(),
                appt.getIsFreeAppointment(),
                appt.getTotalAmount(),

                appt.getConsultationMode(),

                facility.getFacilityId(),
                facility.getName(),
                facility.getPhone(),
                facility.getEmail(),

                branch != null ? branch.getBranchId() : null,
                branch != null ? branch.getName() : null,
                branchAddress,
                branch != null ? branch.getPhone() : null,

                doctor.getStaffId(),
                doctor.getFirstName() + " " + doctor.getLastName(),
                doctor.getEmail(),

                patient.getPatientId(),
                patient.getName(),
                patientContact,

                payment != null ? payment.getApptPaymentId() : null
        );
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     */
    private HttpException failCreateAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.create_appt_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Dto holding validated slot, doctor, patient entities and computed values.
     */
    private record SlotDto(DoctorSlotEntity slotEntity, StaffEntity staffEntity, PatientEntity patientEntity,
                           LocalDateTime holdExpiresAt, boolean isFreeAppt) {
    }

    /**
     * Result of payment processing or free appointment confirmation.
     * Exactly one of the fields will be non-null:
     * - paymentEntity: for paid appointments (pending payment)
     * - meetingDto: for free appointments (immediately confirmed)
     */
    private record ProcessPaymentResult(ApptPaymentEntity paymentEntity, ApptMeetingDto meetingDto) {
    }

    /**
     * Context record containing all entities needed for appointment creation event.
     */
    private record ApptCreatedEventDto(CurrentActor actor, StaffEntity staffEntity, PatientEntity patientEntity,
                                       DoctorSlotEntity slotEntity, BranchEntity branchEntity,
                                       FacilityEntity facilityEntity, ApptEntity apptEntity,
                                       ApptPaymentEntity apptPaymentEntity, ApptMeetingDto apptMeetingDto) {
    }

    //#endregion
}
