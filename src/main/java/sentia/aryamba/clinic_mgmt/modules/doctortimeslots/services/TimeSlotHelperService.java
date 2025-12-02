package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class TimeSlotHelperService {

    private final StaffActorService staffActorService;
    private final DoctorTimeslotRepository patientRepo;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public DoctorTimeslot findByIdInScope(CurrentStaff currentStaff, Long patientId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientRepo.findById(patientId);
        return entity.orElse(null);
    }

    public DoctorTimeslot findByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScope(currentStaff, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public DoctorTimeslot findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScopeOrThrow(currentStaff, patientId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }
}
