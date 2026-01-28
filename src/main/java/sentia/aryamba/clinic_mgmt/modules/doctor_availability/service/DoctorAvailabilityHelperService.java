package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class DoctorAvailabilityHelperService {


    private final StaffActorService staffActorService;
    private final DoctorAvailabilityRepository patientRepo;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public DoctorAvailability findByIdInScope(CurrentStaff currentStaff, Long patientId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientRepo.findById(patientId);
        return entity.orElse(null);
    }

    public DoctorAvailability findByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScope(currentStaff, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MDoctorAvailability.get_doctor_availability_failed_title, ms.get(MDoctorAvailability.get_doctor_availability_failed_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public DoctorAvailability findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScopeOrThrow(currentStaff, patientId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MDoctorAvailability.common_doctor_availability_not_active_title, ms.get(MDoctorAvailability.common_doctor_availability_not_active_detail)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

}
