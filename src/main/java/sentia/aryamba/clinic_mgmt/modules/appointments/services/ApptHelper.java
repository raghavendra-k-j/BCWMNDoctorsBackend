package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApptHelper {

    private final ApptRepo apptRepo;
    private final AppMessageSource ms;

    public ApptEntity findById(Long apptId) {
        return apptRepo.findById(apptId).orElse(null);
    }

    public ApptEntity requiredById(Long apptId) {
        var appEntity = findById(apptId);
        if (appEntity == null) {
            throw new RuntimeException("Appointment not found with ID: " + apptId);
        }
        return appEntity;
    }


    /**
     * Find the appointment by id or throws not found exception
     * */
    public ApptEntity requireByIdOrThrow(Long apptId) {
        var appEntity = findById(apptId);
        if (appEntity == null) {
            HttpError httpError = HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_title), ms.get(MApptMgmt.appt_not_found_error_detail));
            throw HttpException.fromError(httpError);
        }
        return appEntity;
    }

}
