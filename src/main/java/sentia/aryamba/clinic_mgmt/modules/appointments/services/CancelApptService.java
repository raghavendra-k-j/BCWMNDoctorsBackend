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
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancelApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CancellationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.BranchHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service for handling appointment cancellations. Supports both staff and patient actors.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CancelApptService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final StaffAccessService staffAccessService;
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptRefundService apptRefundService;
    private final ApptCancellationHelper apptCancellationHelper;
    private final AppMessageSource ms;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final FacilityHelper facilityHelper;
    private final BranchHelperService branchHelperService;
    private final ApptCancelledEventService apptCancelledEventService;


    //#region Public Entry Points

    /**
     * Returns cancellation context for UI display with refund preview.
     */
    public CancellationContext getCancellationContext(@NotNull CurrentActor actor, @NotNull Long apptId) {
        CancellationContext ctx = new CancellationContext();
        LocalDateTime now = LocalDateTime.now();
        Long facilityId = actor.getFacilityId();

        ctx.setComputedAt(now);
        ctx.setApptId(apptId);

        // Fetch appointment
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (appt == null) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_not_found_detail));
            return ctx;
        }

        ctx.setAppointmentStartTime(appt.getStartsAt());
        ctx.setAppointmentStatus(appt.getStatus());

        // Patient ownership check
        if (actor.getType().isPatient() && !actor.getId().equals(appt.getPatientId())) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail));
            return ctx;
        }

        // Status check
        if (!ApptStatus.TENTATIVE.equals(appt.getStatus()) && !ApptStatus.CONFIRMED.equals(appt.getStatus())) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_invalid_status_detail));
            return ctx;
        }

        // Cancellation lead time
        int minLeadTimeMinutes = actor.getType().isStaff()
                ? apptConfigHelper.getStaffCancellationMinLeadTimeMinutes(facilityId)
                : apptConfigHelper.getPatientCancellationMinLeadTimeMinutes(facilityId);
        ctx.setCancellationLeadTimeMinutes(minLeadTimeMinutes);

        // Cancellation deadline
        LocalDateTime cancellationDeadline = minLeadTimeMinutes > 0
                ? appt.getStartsAt().minusMinutes(minLeadTimeMinutes)
                : null;
        ctx.setCancellationDeadline(cancellationDeadline);

        // Check if within cancellation window
        if (cancellationDeadline != null && now.isAfter(cancellationDeadline)) {
            ctx.setCanCancel(false);
            ctx.setCannotCancelReason(ms.get(MApptMgmt.cancel_appt_outside_window_detail, minLeadTimeMinutes));
            return ctx;
        }

        ctx.setCanCancel(true);

        // Refund window information
        int fullRefundWindowMinutes = apptConfigHelper.getFullRefundWindowMinutes(facilityId);
        LocalDateTime fullRefundCutoff = appt.getStartsAt().minusMinutes(fullRefundWindowMinutes);
        boolean isWithinFullRefundWindow = now.isBefore(fullRefundCutoff);
        long minutesUntilAppt = ChronoUnit.MINUTES.between(now, appt.getStartsAt());

        ctx.setFullRefundWindowMinutes(fullRefundWindowMinutes);
        ctx.setFullRefundCutoff(fullRefundCutoff);
        ctx.setWithinFullRefundWindow(isWithinFullRefundWindow);
        ctx.setMinutesUntilAppointment((int) Math.max(0, minutesUntilAppt));

        // Free appointment check
        ctx.setFreeAppointment(Boolean.TRUE.equals(appt.getIsFreeAppointment()));
        if (ctx.isFreeAppointment() || appt.getPaymentId() == null) {
            ctx.setHasPayment(false);
            return ctx;
        }

        // Payment check
        ApptPaymentEntity payment = apptPaymentRepo.findById(appt.getPaymentId()).orElse(null);
        if (payment == null || !ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            ctx.setHasPayment(false);
            return ctx;
        }

        ctx.setHasPayment(true);
        ctx.setPaymentAmount(payment.getTotalAmount());

        // Compute refund details
        computeRefundDetails(ctx, payment.getTotalAmount(), isWithinFullRefundWindow, facilityId);

        // Staff options
        ctx.setStaffCanEditRefund(apptConfigHelper.isStaffCanEditRefund(facilityId));

        return ctx;
    }

    /**
     * Cancels an appointment and processes refund if applicable.
     * Uses READ_COMMITTED isolation to prevent dirty reads.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails cancelAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid CancelApptReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Access validation
        validateAccessAndPermissions(actor);

        // Fetch appointment
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (apptEntity == null) {
            throw failCancelAppt(HttpError.notFound(ms.get(MApptMgmt.cancel_appt_not_found_detail)));
        }

        // Patient ownership check
        if (actor.getType().isPatient() && !actor.getId().equals(apptEntity.getPatientId())) {
            throw failCancelAppt(HttpError.forbidden(ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail)));
        }

        // Validate cancellable status
        HttpError statusError = validateCancellableStatus(apptEntity);
        if (statusError != null) {
            throw failCancelAppt(statusError);
        }

        // Validate cancellation window
        HttpError windowError = checkCancellationWindow(actor, apptEntity, LocalDateTime.now());
        if (windowError != null) {
            throw failCancelAppt(windowError);
        }

        // Fetch slot
        DoctorSlotEntity slot = doctorSlotRepo.findById(apptEntity.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Slot not found for slotId: " + apptEntity.getSlotId()));

        // Perform cancellation with refund
        ApptRefundEntity refundEntity = performCancellation(actor, apptEntity, slot, req);

        // Fetch entities for event context
        CancellationEntities entities = fetchCancellationEntities(apptEntity, slot);

        // Build event context
        final ApptCancelledEventService.ApptCancelledEventContext eventContext =
                new ApptCancelledEventService.ApptCancelledEventContext(
                        actor,
                        entities.staff(),
                        entities.patient(),
                        slot,
                        entities.facility(),
                        entities.branch(),
                        entities.meeting(),
                        entities.participants(),
                        refundEntity
                );

        // Register post-commit callback
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptCancelledEventService.handle(apptEntity.getApptId(), eventContext);
            }
        });

        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    //#endregion


    //#region Authorization

    /**
     * Validates that the actor has permission to cancel appointments.
     */
    private void validateAccessAndPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_CANCEL);
        }
        // Patients don't need special permissions, only ownership check
    }

    //#endregion


    //#region Validation Helpers

    /**
     * Validates that the appointment status allows cancellation.
     */
    private HttpError validateCancellableStatus(ApptEntity apptEntity) {
        if (ApptStatus.TENTATIVE.equals(apptEntity.getStatus()) || ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            return null;
        }
        return HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_invalid_status_detail));
    }

    /**
     * Checks if the cancellation is within the allowed time window.
     */
    private HttpError checkCancellationWindow(CurrentActor actor, ApptEntity appt, LocalDateTime now) {
        int minLeadTimeMinutes = actor.getType().isStaff()
                ? apptConfigHelper.getStaffCancellationMinLeadTimeMinutes(actor.getFacilityId())
                : apptConfigHelper.getPatientCancellationMinLeadTimeMinutes(actor.getFacilityId());

        if (minLeadTimeMinutes <= 0) {
            return null;
        }

        LocalDateTime latestCancelTime = appt.getStartsAt().minusMinutes(minLeadTimeMinutes);
        if (now.isAfter(latestCancelTime)) {
            return HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_outside_window_detail, minLeadTimeMinutes));
        }

        return null;
    }

    //#endregion


    //#region Cancellation Processing

    /**
     * Performs the actual cancellation with slot release and refund creation.
     */
    private ApptRefundEntity performCancellation(CurrentActor actor, ApptEntity appt, DoctorSlotEntity slot, CancelApptReq req) {
        ApptCancelReasonCode reasonCode = actor.getType().isStaff()
                ? ApptCancelReasonCode.STAFF_REQUEST
                : ApptCancelReasonCode.PATIENT_REQUEST;

        // Release slot with audit
        appSlotBookingHelper.releaseSlot(slot, actor.getId(), actor.getType());

        // Mark as cancelled
        apptCancellationHelper.markAsCancelled(
                appt,
                req.getReason(),
                reasonCode,
                actor.getId(),
                actor.getType()
        );

        // Create refund if applicable
        BigDecimal customAmount = actor.getType().isStaff() ? req.getCustomRefundAmount() : null;
        return apptRefundService.createRefundRequest(appt.getApptId(), actor, customAmount);
    }

    //#endregion


    //#region Entity Fetching

    /**
     * Fetches all entities needed for event context.
     */
    private CancellationEntities fetchCancellationEntities(ApptEntity appt, DoctorSlotEntity slot) {
        // Fetch staff (may not be active)
        var staffEither = staffHelperService.getDoctor(appt.getFacilityId(), slot.getDoctorId());
        StaffEntity staff = staffEither.isValue() ? staffEither.getValue() : null;

        // Fetch patient
        var patientEither = patientHelperService.getActivePatient(appt.getFacilityId(), appt.getPatientId());
        PatientEntity patient = patientEither.isValue() ? patientEither.getValue() : null;

        // Fetch facility
        FacilityEntity facility = facilityHelper.getActiveFacilityOrThrow(appt.getFacilityId());

        // Fetch branch if present
        BranchEntity branch = appt.getBranchId() != null
                ? branchHelperService.getActiveBranchOrThrow(appt.getFacilityId(), appt.getBranchId())
                : null;

        // Fetch meeting and participants if present
        ApptMeetingEntity meeting = apptMeetingRepo.findByApptId(appt.getApptId()).orElse(null);
        List<MeetingParticipantEntity> participants = null;
        if (meeting != null) {
            participants = meetingParticipantRepo.findByMeetingId(meeting.getApptMeetingId());
        }

        return new CancellationEntities(staff, patient, facility, branch, meeting, participants);
    }

    //#endregion


    //#region Refund Calculation

    /**
     * Computes refund percentage and amounts for cancellation context.
     */
    private void computeRefundDetails(CancellationContext ctx, BigDecimal paymentAmount, boolean isFullRefund, Long facilityId) {
        int percentage = isFullRefund ? 100 : apptConfigHelper.getPartialRefundPercentage(facilityId);

        BigDecimal refundAmount = paymentAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        ctx.setRefundPercentage(percentage);
        ctx.setBaseRefundAmount(refundAmount);
        ctx.setFinalRefundAmount(refundAmount);
        ctx.setRefundApplicable(refundAmount.compareTo(BigDecimal.ZERO) > 0);
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     */
    private HttpException failCancelAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Container for all entities needed in cancellation event context.
     */
    private record CancellationEntities(
            StaffEntity staff,
            PatientEntity patient,
            FacilityEntity facility,
            BranchEntity branch,
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants
    ) {}

    //#endregion
}
