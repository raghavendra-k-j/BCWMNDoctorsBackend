package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Service
public class ApptStatusResolver {

    private static final Map<ApptStatus, ApptDerivedStatus> DIRECT_STATUS_MAPPING = Map.of(
            ApptStatus.CONFIRMED, ApptDerivedStatus.CONFIRMED,
            ApptStatus.COMPLETED, ApptDerivedStatus.COMPLETED,
            ApptStatus.CANCELLED, ApptDerivedStatus.CANCELLED
    );

    /**
     * Resolves the derived status based on appointment status, expiry time, and expired flag.
     * Code Review: COMPLETED
     */
    public ApptDerivedStatus resolveApptStatus(
            @NotNull ApptStatus apptStatus,
            LocalDateTime slotExpiresAt,
            @NotNull LocalDateTime now,
            Boolean isExpired
    ) {
        // Handle expired CONFIRMED appointments
        if (apptStatus == ApptStatus.CONFIRMED && Boolean.TRUE.equals(isExpired)) {
            return ApptDerivedStatus.EXPIRED;
        }

        // Direct mapping for simple statuses
        ApptDerivedStatus directStatus = DIRECT_STATUS_MAPPING.get(apptStatus);
        if (directStatus != null) {
            return directStatus;
        }

        // Handle TENTATIVE status with expiry logic
        if (apptStatus == ApptStatus.TENTATIVE) {
            Objects.requireNonNull(slotExpiresAt, "slotExpiresAt is required for TENTATIVE appointments");
            return slotExpiresAt.isBefore(now)
                    ? ApptDerivedStatus.RESERVATION_EXPIRED
                    : ApptDerivedStatus.PAYMENT_PENDING;
        }
        throw new IllegalStateException("Unsupported appointment status: " + apptStatus);
    }

    /**
     * Convenience method with isExpired flag that uses current time
     */
    public ApptDerivedStatus resolveApptStatus(
            @NotNull ApptStatus apptStatus,
            LocalDateTime slotExpiresAt,
            Boolean isExpired
    ) {
        return resolveApptStatus(apptStatus, slotExpiresAt, LocalDateTime.now(), isExpired);
    }


    public ApptDerivedPaymentStatus resolveApptPaymentStatus(
            LocalDateTime slotExpiresAt,
            @NotNull LocalDateTime now,
            boolean isFreeAppt,
            ApptPaymentStatus apptPaymentStatus,
            BigDecimal refundAmount
    ) {
        // No Payment Involved
        if (isFreeAppt) {
            return ApptDerivedPaymentStatus.NO_CHARGE;
        }

        // If payment is involved, payment status must be provided
        Objects.requireNonNull(apptPaymentStatus, "apptPaymentStatus is required for paid appointments");
        if (ApptPaymentStatus.PENDING.equals(apptPaymentStatus)) {
            Objects.requireNonNull(slotExpiresAt, "slotExpiresAt is required for PENDING payment status");
            return slotExpiresAt.isBefore(now)
                    ? ApptDerivedPaymentStatus.RESERVATION_EXPIRED
                    : ApptDerivedPaymentStatus.PENDING;
        }
        if (ApptPaymentStatus.SUCCESS.equals(apptPaymentStatus)) {
            if (refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {
                return ApptDerivedPaymentStatus.REFUNDED;
            } else {
                return ApptDerivedPaymentStatus.PAID;
            }
        }
        if (ApptPaymentStatus.CANCELLED.equals(apptPaymentStatus)) {
            return ApptDerivedPaymentStatus.CANCELLED;
        }
        throw new IllegalStateException("Unsupported appointment payment status: " + apptPaymentStatus);
    }
}