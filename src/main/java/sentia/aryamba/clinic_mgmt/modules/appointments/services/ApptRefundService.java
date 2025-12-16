package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for refund computation and record creation for cancelled appointments.
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Computes refund amount based on cancellation timing and configuration</li>
 *   <li>Creates pending refund records (actual PG processing handled separately)</li>
 *   <li>Supports staff override of refund amount</li>
 * </ul>
 *
 * <h2>Refund Calculation</h2>
 * <pre>
 * 1. Determine refund percentage:
 *    - If now < fullRefundCutoff: 100% (full refund)
 *    - Else: partialRefundPercentage from config
 *
 * 2. Calculate refund:
 *    refundAmount = paymentAmount × percentage%
 *
 * 3. Staff can override:
 *    - customRefundAmount: Uses this instead of computed (capped at paymentAmount)
 * </pre>
 *
 * <h2>Configuration Keys</h2>
 * <ul>
 *   <li>{@code appointments.full-refund-window-minutes} - Default: 1440 (24h)</li>
 *   <li>{@code appointments.partial-refund-percentage} - Default: 50</li>
 *   <li>{@code appointments.staff-can-edit-refund} - Default: true</li>
 * </ul>
 *
 * <h2>Edge Cases</h2>
 * <ul>
 *   <li>Free appointments: No refund created</li>
 *   <li>No payment: No refund created</li>
 *   <li>Unsuccessful payment: No refund created</li>
 *   <li>Refund already exists: Returns existing record</li>
 *   <li>Final refund ≤ 0: No refund record created</li>
 * </ul>
 *
 * @see CancelApptService
 * @see ApptRefundEntity
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptRefundService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo paymentRepo;
    private final ApptRefundRepo refundRepo;
    private final ApptConfigHelper apptConfigHelper;
    private final UIDService uidService;

    /**
     * Computes the refund amount based on cancellation timing.
     * @return refund amount (may be 0 if no refund applicable)
     */
    public BigDecimal computeRefundAmount(
            BigDecimal paymentAmount,
            LocalDateTime appointmentStartTime,
            Long facilityId) {

        int fullRefundWindowMinutes = apptConfigHelper.getFullRefundWindowMinutes(facilityId);
        LocalDateTime fullRefundCutoff = appointmentStartTime.minusMinutes(fullRefundWindowMinutes);
        boolean isFullRefund = LocalDateTime.now().isBefore(fullRefundCutoff);

        int percentage = isFullRefund ? 100 : apptConfigHelper.getPartialRefundPercentage(facilityId);

        return paymentAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Creates a refund record for a cancelled appointment.
     */
    @SuppressWarnings("UnusedReturnValue")
    public ApptRefundEntity createRefundRequest(
            @NotNull Long apptId,
            @NotNull CurrentActor actor,
            BigDecimal customRefundAmount) {

        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null || Boolean.TRUE.equals(appt.getIsFreeAppointment()) || appt.getPaymentId() == null) {
            return null;
        }

        ApptPaymentEntity payment = paymentRepo.findById(appt.getPaymentId())
                .orElseThrow(() -> new DataInConsistentException("Payment not found for paymentId: " + appt.getPaymentId()));

        if (!ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            return null;
        }

        // Check if refund already exists
        Optional<ApptRefundEntity> existingRefund = refundRepo.findByAppointmentId(apptId);
        if (existingRefund.isPresent()) {
            return existingRefund.get();
        }

        // Determine refund amount
        Long facilityId = appt.getFacilityId();
        BigDecimal refundAmount;

        if (actor.getType().isStaff() && customRefundAmount != null && apptConfigHelper.isStaffCanEditRefund(facilityId)) {
            refundAmount = customRefundAmount.min(payment.getTotalAmount()).max(BigDecimal.ZERO);
        } else {
            refundAmount = computeRefundAmount(payment.getTotalAmount(), appt.getStartsAt(), facilityId);
        }

        // Skip if refund = 0
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        ApptRefundEntity refund = new ApptRefundEntity();
        refund.setRefundUid(uidService.generateUID());
        refund.setAppointmentId(apptId);
        refund.setApptPaymentId(payment.getApptPaymentId());
        refund.setFacilityId(facilityId);
        refund.setRefundAmount(refundAmount);
        refund.setRefundReason("Appointment cancelled");
        refund.setStatus(ApptRefundStatus.PENDING);

        if (actor.getType().isStaff()) {
            refund.setInitiatedByStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            refund.setInitiatedByPatientId(actor.getId());
        }

        refundRepo.save(refund);
        return refund;
    }
}
