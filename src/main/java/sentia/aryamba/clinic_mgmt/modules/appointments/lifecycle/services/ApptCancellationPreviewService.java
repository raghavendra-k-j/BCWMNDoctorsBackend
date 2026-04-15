package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptCancellationReasonMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationPreview;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationRestriction;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancellationReasonInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancellationPaymentPreview;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancellationReasonPurpose;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationReasonMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Generates a preview of the consequences of cancelling an appointment.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCancellationPreviewService {

    private final ApptHelper apptHelper;
    private final AppMessageSource ms;
    private final ApptCancellationHelper apptCancellationHelper;
    private final ApptMeetingHelper apptMeetingHelper;
    private final ApptCancellationReasonMasterRepo apptCancellationReasonMasterRepo;

    /**
     * Generates a preview of the cancellation consequences.
     * Code Review: COMPLETED
     */
    public ApptCancellationPreview getCancellationPreview(@NotNull @Valid CurrentActor actor, @NotNull Long apptId) {
        // Check Permissions
        apptHelper.checkPermissionForActor(
                actor, apptId, Permissions.ONLINE_APPOINTMENTS_CANCEL,
                ms.get(MApptMgmt.appt_cancel_preview_failed_title));

        LocalDateTime now = LocalDateTime.now();
        Long facilityId = actor.getFacilityId();

        // Fetch Appointment
        ApptEntity appt = apptHelper.fetchAndAssertApptByFacilityIdAndApptId(
                facilityId, apptId, ms.get(MApptMgmt.appt_cancel_preview_failed_title));

        // Check appointment is in cancellable status
        apptCancellationHelper.assertApptInCancellableStatus(appt.getStatus(), ms.get(MApptMgmt.appt_cancel_preview_failed_title));

        ApptCancellationRestriction restriction = apptCancellationHelper.getCancellationRestriction(appt, actor.getType());

        // Check if meeting is live
        if (restriction == null && shouldBlockForGenericLiveMeeting(appt, actor.getType())) {
            HttpError error = HttpError.conflict(ms.get(MApptMgmt.appt_cancel_preview_meeting_live_detail));
            throw HttpException.fromError(ms.get(MApptMgmt.appt_cancel_common_cancellation_unavailable_now_title), error);
        }

        // Build basic preview info
        ApptCancellationPreview preview = new ApptCancellationPreview();
        preview.setApptId(appt.getApptId());
        preview.setApptStatus(appt.getStatus());
        preview.setApptStartsAt(appt.getStartsAt());
        preview.setIsFreeAppointment(appt.getIsFreeAppointment());

        // Calculate applicable cancellation window
        ApptCancellationWindow cancellationWindow = apptCancellationHelper.calculateCancellationWindow(
                facilityId, actor.getType(), appt.getStartsAt(), now);

        preview.setCancellationWindow(cancellationWindow);

        preview.setRestriction(restriction);

        if (restriction != null) {
            preview.setPayment(null);
            preview.setCancellationReasons(List.of());
            return preview;
        }

        // Calculate Payment & Refund details if applicable
        CancellationPaymentPreview paymentPreview = buildPaymentPreviewIfApplicable(facilityId, appt, now, cancellationWindow);
        preview.setPayment(paymentPreview);
        preview.setCancellationReasons(buildCancellationReasons(facilityId, actor.getType(), null));

        return preview;
    }

    private boolean shouldBlockForGenericLiveMeeting(ApptEntity appt, UserType actorType) {
        if (!apptMeetingHelper.shouldBlockModifyForLiveMeeting(appt, actorType)) {
            return false;
        }
        return !(UserType.STAFF.equals(actorType) && apptMeetingHelper.haveDoctorAndPatientJoined(appt));
    }

    /**
     * Get cancellation reasons for the current actor.
     * Code Review: PENDING
     */
    public List<CancellationReasonInfo> getCancellationReasons(
            @NotNull @Valid CurrentActor actor,
            CancellationReasonPurpose purpose) {
        Long facilityId = actor.getFacilityId();
        return buildCancellationReasons(facilityId, actor.getType(), purpose);
    }

    private List<CancellationReasonInfo> buildCancellationReasons(Long facilityId, UserType actorType, CancellationReasonPurpose purpose) {
        List<ApptCancellationReasonMasterEntity> reasons;

        if (purpose == CancellationReasonPurpose.MODIFY_AVAILABILITY) {
            reasons = apptCancellationReasonMasterRepo
                    .findAllByFacilityIdAndIsActiveTrueAndShowInAvailabilityModificationTrueOrderByAvailabilityModificationDisplayOrderAscLabelAsc(facilityId);
        } else if (UserType.STAFF.equals(actorType)) {
            reasons = apptCancellationReasonMasterRepo
                    .findAllByFacilityIdAndIsActiveTrueAndShowToStaffTrueOrderByStaffDisplayOrderAscLabelAsc(facilityId);
        } else {
            reasons = apptCancellationReasonMasterRepo
                    .findAllByFacilityIdAndIsActiveTrueAndShowToPatientTrueOrderByPatientDisplayOrderAscLabelAsc(facilityId);
        }

        return reasons.stream()
                .map(reason -> new CancellationReasonInfo(
                        reason.getApptCancellationReasonCode(),
                        reason.getLabel(),
                        reason.getRefundPolicy()))
                .toList();
    }

    /**
     * Helper to build payment preview details. Returns null for free appointments.
     * Code Review: COMPLETED
     */
    private CancellationPaymentPreview buildPaymentPreviewIfApplicable(
            Long facilityId,
            ApptEntity appt,
            LocalDateTime wrtDateTime,
            ApptCancellationWindow window
    ) {
        // Return null (hide payment info) if:
        // 1. It is a free appointment
        // 2. OR Cancellation is not allowed (window passed)
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment()) || !window.isAllowed()) {
            return null;
        }

        // Fetch Appointment Payment
        ApptPaymentEntity apptPayment = apptHelper.fetchAndAssertApptPaymentByApptId(
                appt.getApptId(), ms.get(MApptMgmt.appt_cancel_preview_failed_title));

        // Initialize variables with entity data
        BigDecimal totalAmount = apptPayment.getTotalAmount();
        BigDecimal pgFee = null;
        BigDecimal netAmount = null;

        // If payment is received, we have fee and net details
        if (Boolean.TRUE.equals(apptPayment.getIsPaymentReceived())) {
            pgFee = apptPayment.getPgFee();
            netAmount = apptPayment.getNetAmount();
        }

        RefundCalculation refundCalc = null;

        // Calculate Refund only if we have a valid received payment
        if (Boolean.TRUE.equals(apptPayment.getIsPaymentReceived())) {
            refundCalc = apptCancellationHelper.calculateRefund(
                    facilityId, appt.getStartsAt(), wrtDateTime, totalAmount, netAmount, false);
        }

        return CancellationPaymentPreview.builder()
                .totalAmount(totalAmount)
                .pgFee(pgFee)
                .netAmount(netAmount)
                .refundCalculation(refundCalc)
                .apptPaymentStatus(apptPayment.getStatus())
                .isPaymentReceived(apptPayment.getIsPaymentReceived())
                .isPaymentApproved(apptPayment.getIsPaymentApproved())
                .build();
    }
}
