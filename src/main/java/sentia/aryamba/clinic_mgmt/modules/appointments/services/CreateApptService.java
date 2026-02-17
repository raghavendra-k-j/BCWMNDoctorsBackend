package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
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
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.NamedLockService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.BranchHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePgOrderReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * Service for creating new appointments. Supports both staff and patient actors.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CreateApptService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final StaffAccessService staffAccessService;
    private final ApptDtoBuilder apptDtoBuilder;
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
    private final ApptIdGenerator apptIdGenerator;
    private final NamedLockService namedLockService;
    private final ApptNotificationDtoMapper notificationDtoMapper;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final Executor notificationExecutor;

    private final NotificationMessageHandler notificationMessageHandler;
    private final ApptMessageDataMapper apptMessageDataMapper;
    private final EmailSender emailSender;


    /**
     * Handles the creation of a new appointment.
     * READ_COMMITTED isolation is used to prevent dirty reads during slot validation and appointment creation.
     * Code Review: COMPLETED
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails createAppt(@NotNull CurrentActor actor, @NotNull @Valid CreateApptReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Access & PatientId validation
        checkPermissionAndResolvePatientId(actor, req);
        validateBranchForOfflineConsultation(req, actor.getFacilityId());
        validateAmount(req);

        LocalDateTime now = LocalDateTime.now();

        // Acquire lock to prevent concurrent request booking the appointment for same patient
        namedLockService.lock(String.format(ApptKeys.LOCK_APPT_BOOKING_PATIENT_KEY_PATTERN, req.getPatientId()));

        // Acquire resources and validate entities
        BookingContext bookingContext = resolveBookingContext(actor, req, now);

        // Fetch facility and branch (fetch-once pattern)
        FacilityEntity facilityEntity = facilityHelper.fetchAndAssertFacilityActive(actor.getFacilityId(), ms.get(MApptMgmt.create_appt_failed_title));
        BranchEntity branchEntity = req.getBranchId() != null ? branchHelperService.fetchAndAssertBranchActive(actor.getFacilityId(), req.getBranchId(), ms.get(MApptMgmt.create_appt_failed_title)) : null;

        // Persist appointment
        ApptEntity apptEntity = createApptEntity(actor, req, bookingContext);
        apptRepo.save(apptEntity);

        // Hold the slot
        appSlotBookingHelper.holdSlot(bookingContext.slotEntity(), bookingContext.holdExpiresAt(), apptEntity.getApptId(), now, actor.getType(), actor.getActorId());

        // Handle payment or free confirmation
        PaymentOrConfirmationOutcome paymentResult = initiatePaymentOrConfirm(
                actor, apptEntity,
                bookingContext.slotEntity(),
                bookingContext.staffEntity(), bookingContext.patientEntity()
        );

        // Build event dto with all fetched data
        final ApptCreatedEventDto eventDto = new ApptCreatedEventDto(
                bookingContext.staffEntity(), bookingContext.doctorEntity(), bookingContext.patientEntity(),
                bookingContext.slotEntity(), branchEntity, facilityEntity,
                apptEntity, paymentResult.paymentEntity(), paymentResult.meetingDto(),
                actor.getType(), actor.getActorId()
        );

        // Register post-commit callback for sending notifications
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationExecutor.execute(() -> sentApptCreatedNotification(eventDto));
            }
        });

        // Return details
        return apptDtoBuilder.buildApptDetails(apptEntity, actor);
    }


    //#region Authorization and PatientId Resolution

    /**
     * Check the user has permission to create appointment and resolveApptStatus patientId based on actor type.
     * Code Review: COMPLETED
     */
    private void checkPermissionAndResolvePatientId(CurrentActor actor, CreateApptReq req) {
        if (actor.getType().isStaff()) {
            // Check user has permission to create appointment
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CREATE);

            // For staff creating appointment, patientId is mandatory
            if (req.getPatientId() == null) {
                throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_required, "patientId")));
            }
            return;
        }

        // For patients, resolveApptStatus patientId to actorId if not provided
        if (actor.getType().isPatient()) {
            if (req.getPatientId() == null) {
                req.setPatientId(actor.getActorId());
            } else if (!req.getPatientId().equals(actor.getActorId())) {
                throw failCreateAppt(HttpError.forbidden(ms.get(MError.field_invalid_reasoned, "patientId", "Patients can only create appointments for themselves")));
            }
            return;
        }
        throw new IllegalStateException("Unsupported actor type: " + actor.getType());
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Validates the branch exists and active for {@link ConsultationMode#OFFLINE}
     * Code Review: COMPLETED
     */
    private void validateBranchForOfflineConsultation(CreateApptReq req, Long facilityId) {
        if (ConsultationMode.OFFLINE.equals(req.getConsultationMode())) {
            if (req.getBranchId() == null) {
                throw failCreateAppt(HttpError.badRequest(ms.get(MError.field_required, "branchId")));
            }
            branchHelperService.assertBranchActive(facilityId, req.getBranchId(), ms.get(MApptMgmt.create_appt_failed_title));
        }
    }

    /**
     * Validates the amount is within configured payment gateway limits.
     * Code Review: COMPLETED
     */
    private void validateAmount(CreateApptReq req) {
        BigDecimal amount = req.getTotalAmount();
        // TODO: Verify the amount from patients or not allow editing of amount from patient side
        // Zero amount is always valid (free appointment), Later validations will handle free appt logic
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
     * Resolves and validates the booking context including slot, doctor, patient, and overlapping appointments.
     * Code Review: COMPLETED
     */
    private BookingContext resolveBookingContext(CurrentActor actor, CreateApptReq req, LocalDateTime now) {
        boolean isFreeAppt = req.getTotalAmount().compareTo(BigDecimal.ZERO) == 0;

        // Validate and lock slot
        var slotEither = appSlotBookingHelper.fetchAndVerifyBookableSlot(actor.getFacilityId(), req.getSlotId(), now, false);
        if (slotEither.isError()) {
            throw failCreateAppt(slotEither.getError());
        }
        DoctorSlotEntity slotEntity = slotEither.getValue();

        // Fetch Active Doctor and Patient
        var staffEntity = staffHelperService.fetchAndAssertDoctorActive(actor.getFacilityId(), slotEntity.getDoctorId(), ms.get(MApptMgmt.create_appt_failed_title));
        var doctorEntity = staffHelperService.requireDoctorEntityDoctor(staffEntity);
        var patientEntity = patientHelperService.fetchAndAssertPatientActive(actor.getFacilityId(), req.getPatientId(), ms.get(MApptMgmt.create_appt_failed_title));

        // Check overlapping appointments for patient
        var conflictingPatientAppt = appSlotBookingHelper.findConflictingPatientAppt(patientEntity.getPatientId(), slotEntity.getStartsAt(), slotEntity.getEndsAt(), null);
        if (conflictingPatientAppt != null) {
            String formattedStart = dateTimeUtils.fmtDateTime(conflictingPatientAppt.getStartsAt());
            String formattedEnd = dateTimeUtils.fmtTime(conflictingPatientAppt.getEndsAt());
            throw failCreateAppt(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
        }

        // Compute hold expiry
        int timeoutMinutes = apptConfigHelper.getSlotHoldDurationMinutes(actor.getFacilityId());
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(timeoutMinutes);

        return new BookingContext(slotEntity, staffEntity, doctorEntity, patientEntity, holdExpiresAt, isFreeAppt);
    }

    //#endregion


    //#region Payment Processing

    /**
     * Handles payment entity creation for paid appointments or confirms free appointments.
     *
     * @return PaymentOrConfirmationOutcome containing either:
     * - paymentEntity (for paid appointments, meetingDto is null)
     * - meetingDto (for free appointments, paymentEntity is null)
     * Code Review: COMPLETED
     */
    private PaymentOrConfirmationOutcome initiatePaymentOrConfirm(CurrentActor actor, ApptEntity apptEntity, DoctorSlotEntity slotEntity, StaffEntity staffEntity, PatientEntity patientEntity) {
        if (apptEntity.getIsFreeAppointment()) {
            // Free appointment - directly confirm and get meeting result
            ApptConfirmResultDto apptConfirmResultDto = apptConfirmationHelper.persistFreeConfirmation(
                    apptEntity, slotEntity,
                    staffEntity, patientEntity,
                    LocalDateTime.now(),
                    actor.getType(), actor.getActorId()
            );
            return new PaymentOrConfirmationOutcome(null, apptConfirmResultDto.getApptMeetingDto());
        } else {
            // Paid appointment - create payment entity and Pg order
            ApptPaymentEntity paymentEntity = createApptPaymentEntity(
                    apptEntity.getApptId(),
                    apptEntity.getTotalAmount(),
                    actor.getType(),
                    actor.getActorId()
            );
            apptPaymentRepo.save(paymentEntity);

            // Link payment to appointment
            apptEntity.setApptPaymentId(paymentEntity.getApptPaymentId());
            apptRepo.save(apptEntity);

            // Create PG order
            PgOrder pgOrder = createPgOrder(
                    apptEntity.getFacilityId(),
                    apptEntity.getApptId(),
                    paymentEntity.getApptPaymentId(),
                    paymentEntity.getTotalAmount(),
                    paymentEntity.getReceiptId()
            );

            // Update payment entity with PG order details
            paymentEntity.setPgOrderId(pgOrder.getPgOrderId());
            apptPaymentRepo.save(paymentEntity);

            return new PaymentOrConfirmationOutcome(paymentEntity, null);
        }
    }


    /**
     * Creates a payment gateway order for the appointment.
     * Code Review: COMPLETED
     */
    private PgOrder createPgOrder(Long facilityId, Long apptId, Long apptPaymentId, BigDecimal totalAmount, String receiptId) {
        Map<String, String> notes = new HashMap<>();
        notes.put(AppApptConfig.APPT_PG_APPT_ID_KEY, apptId.toString());
        notes.put(AppApptConfig.APPT_PG_PAYMENT_ID_KEY, apptPaymentId.toString());
        CreatePgOrderReq req = new CreatePgOrderReq();
        req.setAmount(totalAmount);
        req.setReceiptId(receiptId);
        req.setNotes(notes);
        return pgOrderService.createOrder(facilityId, req);
    }

    //#endregion


    //#region Entity Creation Helpers

    /**
     * Constructs and initializes a new appointment entity from the request and context.
     * Code Review: COMPLETED
     */
    private ApptEntity createApptEntity(CurrentActor actor, CreateApptReq req, BookingContext bookingContext) {
        ApptEntity appt = new ApptEntity();
        appt.setApptId(apptIdGenerator.generateUniqueApptId());

        // Core Identifiers
        appt.setFacilityId(actor.getFacilityId());
        appt.setBranchId(req.getBranchId());
        appt.setPatientId(req.getPatientId());
        appt.setDoctorId(bookingContext.staffEntity().getStaffId());
        appt.setSlotId(bookingContext.slotEntity().getSlotId());

        // Appointment Timing and Status
        appt.setApptDate(bookingContext.slotEntity().getStartsAt().toLocalDate());
        appt.setStartsAt(bookingContext.slotEntity().getStartsAt());
        appt.setEndsAt(bookingContext.slotEntity().getEndsAt());
        appt.setStatus(ApptStatus.TENTATIVE);

        // Payment Details
        appt.setTotalAmount(req.getTotalAmount());
        appt.setIsFreeAppointment(bookingContext.isFreeAppt());

        // Mode, Type, Category, Reason, Symptoms
        appt.setConsultationMode(req.getConsultationMode());
        appt.setClinicalCategoryId(req.getClinicalCategoryId());
        appt.setApptTypeId(req.getApptTypeId());
        appt.setReason(req.getReason());
        appt.setSymptoms(req.getSymptoms());

        // Has Records to Upload
        appt.setHasMedicalRecordsToUpload(Boolean.TRUE.equals(req.getHasMedicalRecordsToUpload()));

        // Hold Expiry
        appt.setHoldExpiresAt(bookingContext.holdExpiresAt());

        // Audit fields
        appt.setCreatedBy(actor.getActorId());
        appt.setCreatedByUserType(actor.getType());
        appt.setUpdatedBy(actor.getActorId());
        appt.setUpdatedByUserType(actor.getType());

        return appt;
    }

    /**
     * Creates an initial payment entity for the appointment
     * Code Review: COMPLETED
     */
    private ApptPaymentEntity createApptPaymentEntity(Long apptId, BigDecimal totalAmount, UserType actorType, String actorId) {
        ApptPaymentEntity apptPayment = new ApptPaymentEntity();
        apptPayment.setApptPaymentId(apptIdGenerator.generateUniquePaymentId());

        apptPayment.setApptId(apptId);
        apptPayment.setStatus(ApptPaymentStatus.PENDING);
        apptPayment.setTotalAmount(totalAmount);
        apptPayment.setIsPaymentReceived(false);
        apptPayment.setIsPaymentApproved(false);
        apptPayment.setIsPaymentReceivedPostCancel(false);
        apptPayment.setNeedsHumanReview(false);

        apptPayment.setCreatedBy(actorId);
        apptPayment.setCreatedByUserType(actorType);
        apptPayment.setUpdatedBy(actorId);
        apptPayment.setUpdatedByUserType(actorType);
        return apptPayment;
    }
    //#endregion


    //#region Post-Commit Event Handling

    /**
     * Send appointment created/confirmed notifications to patient
     * Code Review: COMPLETED
     */
    private void sentApptCreatedNotification(ApptCreatedEventDto eventDto) {
        var apptEntity = eventDto.apptEntity;
        var patient = eventDto.patientEntity;
        var staff = eventDto.staffEntity;
        var doctor = eventDto.doctorEntity;
        var payment = eventDto.apptPaymentEntity;

        // Build base notification dto with common appointment details
        ApptBaseNotificationDto baseNotificationDto = notificationDtoMapper
                .buildBaseDto(apptEntity, patient, staff, doctor, eventDto.apptMeetingDto);

        // Send Email Notification
        sendEmailNotificationsIfApplicable(eventDto, patient, baseNotificationDto);

        if (ApptStatus.CONFIRMED.equals(eventDto.apptEntity.getStatus())) {
            // Confirmed appointment - send booking confirmation notification
            ApptMessageData apptMessageData = apptMessageDataMapper.bookingConfirmation(apptEntity, patient, staff, payment);
            notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.AppointmentBookingConfirmationPatient, patient.getPhone(), patient.getWhatsappNo());
        } else {
            // Tentative appointment - ask user to make payment
            ApptMessageData apptMessageData = apptMessageDataMapper.paymentConfirmation(apptEntity, patient, staff, payment);
            notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.PaymentInitiate, patient.getPhone(), patient.getWhatsappNo());
        }
    }

    /**
     * Send email notifications based on appointment status and enabled channels and patient email availability
     * Code Review: COMPLETED
     */
    private void sendEmailNotificationsIfApplicable(ApptCreatedEventDto eventDto, PatientEntity patient, ApptBaseNotificationDto baseNotificationDto) {
        ApptStatus apptStatus = eventDto.apptEntity().getStatus();
        if (ApptStatus.CONFIRMED.equals(apptStatus)) {
            // Send Email notification for confirmed appointment if patient has email and channel is enabled
            var channels = apptConfigHelper.getConfirmNotificationChannels(eventDto.apptEntity.getFacilityId());
            if (channels.contains(Channel.EMAIL) && StringUtils.isNotBlank(patient.getEmail())) {
                emailSender.sendEmailFromTemplate(eventDto.patientEntity.getEmail(), ApptTemplateKeys.EMAIl_APPT_CONFIRMED_PATIENT, baseNotificationDto);
            }
        } else {
            // Send Email notification for tentative appointment if patient has email and channel is enabled, to inform about hold and payment
            var channels = apptConfigHelper.getCreateNotificationChannels(eventDto.apptEntity.getFacilityId());
            if (channels.contains(Channel.EMAIL) && StringUtils.isNotBlank(patient.getEmail())) {
                emailSender.sendEmailFromTemplate(eventDto.patientEntity.getEmail(), ApptTemplateKeys.EMAIl_APPT_CREATED_PATIENT, baseNotificationDto);
            }
        }
    }
    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     * Code Review: COMPLETED
     */
    private HttpException failCreateAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.create_appt_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Dto holding validated slot, doctor, patient entities and computed values.
     * Code Review: COMPLETED
     */
    private record BookingContext(DoctorSlotEntity slotEntity, StaffEntity staffEntity, DoctorEntity doctorEntity,
                                  PatientEntity patientEntity,
                                  LocalDateTime holdExpiresAt, boolean isFreeAppt) {
    }

    /**
     * Result of payment processing or free appointment confirmation.
     * - paymentEntity: for paid appointments (pending payment) or null for free appointments
     * - meetingDto: for free appointments (immediately confirmed) or null for paid appointments
     * Code Review: COMPLETED
     */
    private record PaymentOrConfirmationOutcome(ApptPaymentEntity paymentEntity, ApptMeetingDto meetingDto) {
    }

    /**
     * Context record containing all entities needed for processing post-creation events.
     * Code Review: COMPLETED
     */
    private record ApptCreatedEventDto(StaffEntity staffEntity, DoctorEntity doctorEntity, PatientEntity patientEntity,
                                       DoctorSlotEntity slotEntity, BranchEntity branchEntity,
                                       FacilityEntity facilityEntity, ApptEntity apptEntity,
                                       ApptPaymentEntity apptPaymentEntity, ApptMeetingDto apptMeetingDto,
                                       UserType actorType, String actorId) {
    }

    //#endregion

    //#region SMS/WhatsApp Notification (Legacy)

    private void sendMessageNotification(ApptCreatedEventDto eventDto) throws Exception {
        if (eventDto == null) {
            return;
        }
        var apptEntity = eventDto.apptEntity;
        var patient = eventDto.patientEntity;
        var doctor = eventDto.staffEntity();
        var payment = eventDto.apptPaymentEntity;

        if (apptEntity == null || patient == null || doctor == null) {
            return;
        }

        /*Send Notification for confirmed appointment(free appointments confirmed at creation) */
        if (ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            ApptMessageData apptMessageData = apptMessageDataMapper.bookingConfirmation(apptEntity, patient, doctor);
            notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.AppointmentBookingConfirmationPatient, patient.getPhone(), patient.getWhatsappNo());
        } else {
            // Tentative appointment - ask user to make payment
            ApptMessageData apptMessageData = apptMessageDataMapper.paymentConfirmation(apptEntity, patient, doctor, payment);
            notificationMessageHandler.triggerNotification(apptMessageData, NotificationUseCase.PaymentInitiate, patient.getPhone(), patient.getWhatsappNo());
        }
    }

    //#endregion
}
