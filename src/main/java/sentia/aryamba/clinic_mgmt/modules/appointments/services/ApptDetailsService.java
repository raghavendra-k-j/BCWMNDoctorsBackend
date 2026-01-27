package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPaymentInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

/**
 * Service for getting appointment details.
 * <p>
 * Code Review: COMPLETED
 */
@RequiredArgsConstructor
@Service
@Validated
public class ApptDetailsService {

    private final ApptRepo apptRepo;
    private final ApptDtoBuilder apptDtoBuilder;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AppMessageSource ms;
    private final ApptHelper apptHelper;

    /**
     * Gets appointment details by ID.
     * Code Review: COMPLETED
     */
    public ApptDetails getApptDetailsById(CurrentActor actor, @NotNull Long apptId) {
        ApptEntity appt = validateAccessAndGetAppt(actor, apptId, ms.get(MApptMgmt.get_appt_failed_title));
        return apptDtoBuilder.buildApptDetails(appt);
    }

    /**
     * Gets payment info for an appointment.
     * Enforces the same security constraints as appointment details.
     */
    public ApptPaymentInfo getApptPaymentInfo(CurrentActor actor, @NotNull Long apptId) {
        ApptEntity appt = validateAccessAndGetAppt(actor, apptId, ms.get(MApptMgmt.get_appt_payment_info_failed_title));
        if (appt.getIsFreeAppointment()) {
            throw HttpException.fromError(HttpError.badRequest(ms.get(MError.invalid_request_reasoned_detail, "Free appointments do not have payment info")));
        }
        return apptDtoBuilder.buildApptPaymentInfo(appt.getApptPaymentId(), appt.getStatus());
    }

    /**
     * Validates access and retrieves the appointment entity.
     * Code Review: COMPLETED
     */
    private ApptEntity validateAccessAndGetAppt(CurrentActor actor, Long apptId, String errorTitle) {
        ApptEntity appt = apptRepo.findById(apptId).orElseThrow(() -> HttpException.fromError(HttpError.notFound(errorTitle, ms.get(MApptMgmt.get_appt_not_found_detail))));
        if (actor != null) {
            apptHelper.checkPermissionForActor(actor, apptId, Permissions.ONLINE_APPOINTMENTS_VIEW, errorTitle);
        }
        return appt;
    }
}