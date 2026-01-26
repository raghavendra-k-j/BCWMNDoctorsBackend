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
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.models.AcceptPaymentFromClientReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsHelper;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class AcceptPaymentFromClientService {

    private final AcceptPaymentService acceptPaymentService;
    private final PgOrderService pgOrderService;
    private final AppMessageSource ms;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptDetailsHelper apptDetailsHelper;

    public ApptDetails acceptFromClient(@NotNull @Valid AcceptPaymentFromClientReq req) {
        verifySignature(req);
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
            throw failAccept(error);
        }
    }

    /**
     * Verifies the payment signature from the client request
     * Code Review: COMPLETED
     */
    private void verifySignature(AcceptPaymentFromClientReq req) {
        // Verify payment signature
        var signValid = pgOrderService.verifyPaymentSignature(
                req.getFacilityId(), req.getPgOrderId(), req.getPgPaymentId(), req.getPgSignature());
        if (!signValid) {
            throw failAccept(HttpError.badRequest(ms.get(MApptMgmt.appt_payment_accept_sign_verification_failed_detail)));
        }
        Long apptId = apptPaymentRepo.findApptIdByPgOrderId(req.getPgOrderId()).orElse(null);
        if (!req.getApptId().equals(apptId)) {
            throw failAccept(HttpError.conflict(ms.get(MApptMgmt.appt_payment_accept_sign_verification_failed_detail)));
        }
    }

    /**
     * Generates an HttpException based on the provided HttpError
     * Code Review: COMPLETED
     */
    private HttpException failAccept(HttpError error) {
        String title = ms.get(MApptMgmt.appt_payment_accept_failed_title);
        return HttpException.fromError(title, error);
    }
}
