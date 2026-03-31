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
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationReasonConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CancelWindowExpiredException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.CancelMultipleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CancelMultipleApptService {

    private final CancelApptApi cancelApptApi;
    private final ApptHelper apptHelper;
    private final AppMessageSource ms;
    private final DateTimeUtils dateTimeUtils;

    /**
     * Cancels an appointment on behalf of a client (patient).
     * <li>Validates actor permissions.</li>
     */
    public List<ApptDetails> cancel(@NotNull CurrentActor actor, @NotNull @Valid CancelMultipleApptReq req) {
        validateReasonCode(actor, req);

        List<ApptDetails> cancelledAptList = new ArrayList<>();
        List<Long> apptIdList = req.getApptIdList();
        for(Long apptId : apptIdList) {
            // Check Permissions
            apptHelper.checkPermissionForActor(
                    actor, apptId,
                    Permissions.ONLINE_APPOINTMENTS_CANCEL, ms.get(MApptMgmt.cancel_appt_failed_title));

            // Perform Cancellation
            try {
                cancelledAptList.add(cancelApptApi.cancel(
                        apptId,
                        req.getReasonCode(),
                        req.getReason(),
                        null,
                        false,
                        actor.getType(),
                        actor.getActorId(),
                        ms.get(MApptMgmt.cancel_appt_failed_title)
                ));

            } catch (CancelNotAllowedInThisStatusException e) {
                HttpError error = HttpError.badRequest(ms.get(MApptMgmt.cancel_appt_invalid_status_detail));
                throw failCancel(error);
            } catch (CancelWindowExpiredException e) {
                var window = e.getWindow();
                LocalDateTime deadline = window.getDeadline();
                String formattedDeadline = dateTimeUtils.fmtDateTime(deadline);
                String msg = ms.get(MApptMgmt.cancel_appt_window_expired_detail, formattedDeadline);
                HttpError error = HttpError.badRequest(msg);
                throw failCancel(error);
            }
        }
        return cancelledAptList;
    }

    private void validateReasonCode(CurrentActor actor, CancelMultipleApptReq req) {
        if (req.getReasonCode() == null || req.getReasonCode().isBlank()) {
            HttpError error = HttpError.badRequest("Cancellation reason code is required.");
            throw failCancel(error);
        }
        if (ApptCancellationReasonConst.REASON_CODE_OTHER.equals(req.getReasonCode()) && !UserType.STAFF.equals(actor.getType())) {
            HttpError error = HttpError.badRequest("Only staff can use the selected cancellation reason.");
            throw failCancel(error);
        }
    }

    /**
     * Helper method to throw HttpException for cancellation failures.
     * Code Review: COMPLETED
     */
    private HttpException failCancel(HttpError error) {
        String title = ms.get(MApptMgmt.cancel_appt_failed_title);
        throw HttpException.fromError(title, error);
    }

}

