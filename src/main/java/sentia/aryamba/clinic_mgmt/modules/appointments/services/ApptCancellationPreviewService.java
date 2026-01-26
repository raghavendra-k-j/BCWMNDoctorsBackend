package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationPreview;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancellationWindow;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.time.LocalDateTime;

/**
 * Service for generating appointment cancellation previews.
 * Provides detailed breakdown of cancellation eligibility, refund calculations, and restrictions.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCancellationPreviewService {

    private final ApptCancellationHelper apptCancellationHelper;
    private final ApptCancellationRefundCalculator apptCancellationRefundCalculator;
    private final ApptConfigHelper apptConfigHelper;
    private final AppApptConfig appApptConfig;
    private final ApptHelper apptHelper;
    private final AppMessageSource ms;


    //#region Get Cancellation Preview

    /**
     * Provides a preview of appointment cancellation details including eligibility and refund breakdown.
     * Code Review: COMPLETED
     */
    public ApptCancellationPreview getApptCancellationPreview(@NotNull CurrentActor actor, @NotNull Long apptId) {
//        LocalDateTime now = LocalDateTime.now();
//        Long facilityId = actor.getFacilityId();
//
//        // Validate permissions and fetch appointment
//        ApptEntity apptEntity = apptCancellationHelper.assertCanCancelAndFetch(
//                actor, apptId, ms.get(MApptMgmt.appt_cancel_preview_failed_title));
//
//        // Check if appointment is free or paid
//        boolean isFreeAppt = Boolean.TRUE.equals(apptEntity.getIsFreeAppointment());
//
//        // Fetch payment entity if applicable
//        ApptPaymentEntity paymentEntity = null;
//        if (!isFreeAppt) {
//            paymentEntity = apptHelper.fetchAndAssertApptPaymentByApptId(
//                    apptEntity.getApptId(),
//                    ms.get(MApptMgmt.appt_cancel_preview_failed_title)
//            );
//        }
//
//        // Build and return preview
//        return buildCancellationPreview(apptEntity, isFreeAppt, paymentEntity, actor.getType(), actor.getActorId());
        return null;
    }

    //#endregion


    //#region Context Building

    /**
     * Builds the context needed for preview generation.
     * Code Review: COMPLETED
     */
    private PreviewContext buildPreviewContext(ApptEntity apptEntity, LocalDateTime now) {


//        return new PreviewContext(apptEntity, paymentEntity, isFreeAppt, now);
        return null;
    }

    //#endregion


    //#region Preview Building

    /**
     * Constructs the complete cancellation preview from the context.
     * Code Review: COMPLETED
     */
    private ApptCancellationPreview buildCancellationPreview(
            ApptEntity apptEntity,
            boolean isFreeAppt,
            ApptPaymentEntity paymentEntity,
            String actorType,
            Long facilityId
    ) {
//        ApptCancellationPreview preview = new ApptCancellationPreview();
//
//        // Basic appointment properties
//        preview.setApptId(apptEntity.getApptId());
//        preview.setApptStartsAt(apptEntity.getStartsAt());
//        preview.setApptStatus(apptEntity.getStatus());
//
//
//        preview.setFreeAppointment(isFreeAppt);
//        if (!isFreeAppt) {
//            assert paymentEntity != null;
//            preview.setPaymentReceived(Boolean.TRUE.equals(paymentEntity.getIsPaymentReceived()));
//            preview.setPaymentReceivedPostCancellation(Boolean.TRUE.equals(paymentEntity.getIsPaymentReceivedPostCancel()));
//            preview.setPaymentApproved(Boolean.TRUE.equals(paymentEntity.getIsPaymentApproved()));
//        } else {
//            assert paymentEntity == null;
//            preview.setPaymentReceived(false);
//            preview.setPaymentReceivedPostCancellation(false);
//            preview.setPaymentApproved(false);
//        }
//
//        // Configuration properties
//        preview.setCanStaffEditRefundAmount(apptConfigHelper.canStaffEditRefund(facilityId));
//        preview.setMinimumRefundableAmount(appApptConfig.getApptMinRefundAmt());
//
//        // Payment status properties
//        setPaymentStatusProperties(preview, context);
//
//        // Calculate cancellation window
//        ApptCancellationWindow window = apptCancellationHelper.getCancellationWindow(
//                facilityId,
//                actor.getType(),
//                context.now(),
//                apptEntity.getStartsAt()
//        );
//        preview.setCancellationWindow(window);
//
//        // Early exit if cancellation is blocked
//        if (!window.isAllowed()) {
//            return preview;
//        }
//
//        // Calculate refund if applicable (only for paid appointments with successful payment)
//        calculateAndSetRefund(preview, context, facilityId);
//
//        return preview;
        return null;
    }

    /**
     * Sets payment status properties on the preview.
     * Code Review: COMPLETED
     */
    private void setPaymentStatusProperties(ApptCancellationPreview preview, PreviewContext context) {
//        preview.setFreeAppointment(context.isFreeAppt());
//
//        if (context.isFreeAppt() || context.paymentEntity() == null) {
//            preview.setPaymentReceived(false);
//            preview.setPaymentReceivedPostCancellation(false);
//            preview.setPaymentApproved(false);
//            return;
//        }
//
//        ApptPaymentEntity payment = context.paymentEntity();
//        preview.setPaymentReceived(Boolean.TRUE.equals(payment.getIsPaymentReceived()));
//        preview.setPaymentReceivedPostCancellation(Boolean.TRUE.equals(payment.getIsPaymentReceivedPostCancel()));
//        preview.setPaymentApproved(Boolean.TRUE.equals(payment.getIsPaymentApproved()));
    }

    /**
     * Calculates and sets refund information on the preview if applicable.
     * Refund calculation is only performed for paid appointments with successful payment status.
     * Code Review: COMPLETED
     */
    private void calculateAndSetRefund(ApptCancellationPreview preview, PreviewContext context, Long facilityId) {
        ApptPaymentEntity paymentEntity = context.paymentEntity();

        // No refund calculation for free appointments or non-successful payments
        if (paymentEntity == null || !ApptPaymentStatus.SUCCESS.equals(paymentEntity.getStatus())) {
            return;
        }

        // Calculate refund breakdown (includes eligibility check)
        RefundCalculation breakdown = apptCancellationRefundCalculator.calculateRefundBreakdown(
                context.apptEntity(),
                paymentEntity,
                facilityId,
                context.now()
        );
//        preview.setRefundCalculation(breakdown);
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     * Code Review: COMPLETED
     */
    @SuppressWarnings("unused")
    private HttpException failGetPreview(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.appt_cancel_preview_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Context record holding all entities needed for preview generation.
     * Code Review: COMPLETED
     */
    private record PreviewContext(
            ApptEntity apptEntity,
            ApptPaymentEntity paymentEntity,
            boolean isFreeAppt,
            LocalDateTime now
    ) {
    }

    //#endregion
}

