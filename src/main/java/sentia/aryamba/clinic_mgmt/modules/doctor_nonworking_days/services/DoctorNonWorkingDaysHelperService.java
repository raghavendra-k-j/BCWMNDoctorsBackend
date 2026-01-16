package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorNonWorkingDaysHelperService {


    private final StaffActorService staffActorService;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public List<DoctorNonWorkingDay> findByIdInScope(CurrentStaff currentStaff, Long batchId, Long doctorId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = doctorNonWorkingDayRepository.findByDoctorIdAndBatchId(doctorId,batchId);
        return entity.orElse(null);
    }

    public List<DoctorNonWorkingDay> findByIdInScopeOrThrow(CurrentStaff currentStaff, Long batch,Long doctorId) {
        var entity = findByIdInScope(currentStaff, batch,doctorId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public List<DoctorNonWorkingDay> findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long batchId,Long doctorId) {
        var entity = findByIdInScopeOrThrow(currentStaff, batchId,doctorId);
       /* if (Boolean.FALSE.equals(entity.getAc())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }
}
