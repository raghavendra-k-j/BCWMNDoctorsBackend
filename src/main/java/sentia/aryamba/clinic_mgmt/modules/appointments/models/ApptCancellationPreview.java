package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.time.LocalDateTime;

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

    /**
     * see {@link ApptEntity#getIsFreeAppointment()} for more details
     */
    private Boolean isFreeAppointment;

    /**
     * Computed Applicable cancellation window details.
     * See {@link ApptCancellationWindow} for more details.
     */
    private ApptCancellationWindow cancellationWindow;

    /**
     * If not free appointment, contains payment related cancellation info
     * See {@link CancellationPaymentPreview} for more details.
     */
    private CancellationPaymentPreview payment;
}
