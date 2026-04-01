package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Context information for appointment cancellation preview.
 * Provides complete breakdown of cancellation eligibility, refund calculations, and restrictions.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApptCancellationPreview {

    private Long apptId;
    private ApptStatus apptStatus;
    private LocalDateTime apptStartsAt;
    private Boolean isFreeAppointment;

    /**
     * Computed Applicable cancellation window details.
     */
    private ApptCancellationWindow cancellationWindow;

    /**
     * If not free appointment, contains payment related cancellation info
     */
    private CancellationPaymentPreview payment;

    /**
     * Explicit restriction details for cancellation attempts blocked by business rules.
     */
    private ApptCancellationRestriction restriction;

    private List<CancellationReasonInfo> cancellationReasons;
}
