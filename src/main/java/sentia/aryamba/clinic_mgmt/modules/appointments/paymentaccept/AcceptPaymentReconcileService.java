package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentReconcileReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsHelper;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class AcceptPaymentReconcileService {

    private final AcceptPaymentService acceptPaymentService;
    private final AppMessageSource ms;
    private final ApptDetailsHelper apptDetailsHelper;

    public ApptDetails acceptReconcile(@NotNull @Valid AcceptPaymentReconcileReq req) {
        try {
            acceptPaymentService.accept(req.getApptId());
            return apptDetailsHelper.buildApptDetails(req.getApptId());
        } catch (PaymentAlreadyAcceptedException e) {
            return apptDetailsHelper.buildApptDetails(req.getApptId());
        } catch (NoSuccessfulPaymentException | RefundExistsBeforeAcceptException | PaymentUnknowException |
                 FreeApptException e) {
            var error = HttpError.serverError(ms.get(MApptMgmt.accept_payment_invalid_pg_payment_id_detail));
            error.setSeverity(Severity.CRITICAL);
            error.setCause(e);
            throw failReconcile(error);
        }
    }

    /**
     * Generates an HttpException based on the provided HttpError
     * Code Review: COMPLETED
     */
    private HttpException failReconcile(HttpError error) {
        String title = ms.get(MApptMgmt.appt_payment_accept_reconcile_title);
        return HttpException.fromError(title, error);
    }

}
