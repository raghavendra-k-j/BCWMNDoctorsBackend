package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RefundCalculation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Helper for refund calculation logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class ApptRefundHelper {

    private final ApptConfigHelper apptConfigHelper;

    //#region Refund Calculation

    /**
     * Calculates refund breakdown for UI display.
     */
    public RefundCalculation calculateRefundBreakdown(@NotNull ApptEntity apptEntity, @NotNull ApptPaymentEntity apptPaymentEntity, @NotNull Long facilityId, @NotNull LocalDateTime now) {
        BigDecimal amountPaid = apptPaymentEntity.getTotalAmount();
        BigDecimal pgFee = apptPaymentEntity.getPgFee() != null ? apptPaymentEntity.getPgFee() : BigDecimal.ZERO;

        // Calculate Net Basis
        BigDecimal amountAfterPgFee = amountPaid.subtract(pgFee);
        if (amountAfterPgFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new DataInConsistentException("PG Fee cannot exceed Total Amount Paid")
                    .addDataItem("apptId", apptEntity.getApptId())
                    .addDataItem("amountPaid", amountPaid)
                    .addDataItem("pgFee", pgFee);
        }

        // Determine Time Tier
        int earlyCutoffMinutes = apptConfigHelper.getEarlyRefundCutoffMinutes(facilityId);
        LocalDateTime earlyRefundCutoff = apptEntity.getStartsAt().minusMinutes(earlyCutoffMinutes);
        RefundTier tier = now.isBefore(earlyRefundCutoff) ? RefundTier.EARLY : RefundTier.LATE;

        // Get & Validate Percentage
        int percentage = apptConfigHelper.getRefundPercentage(facilityId, tier);
        if (percentage < 0 || percentage > 100) {
            throw new DataInConsistentException("Invalid Refund Percentage Configuration")
                    .addDataItem("tier", tier)
                    .addDataItem("percentage", percentage);
        }

        // Calculate Refund: (Net_Amount * Percentage) / 100
        BigDecimal calculatedAmount = amountAfterPgFee
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return new RefundCalculation(
                amountPaid,
                pgFee,
                amountAfterPgFee,
                tier,
                earlyRefundCutoff,
                earlyCutoffMinutes,
                percentage,
                calculatedAmount
        );
    }
    //#endregion
}
