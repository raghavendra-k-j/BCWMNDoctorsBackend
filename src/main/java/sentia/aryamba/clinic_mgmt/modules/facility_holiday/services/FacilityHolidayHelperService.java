package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class FacilityHolidayHelperService {

    private final StaffActorService staffActorService;
    private final FacilityHolidayRepository facilityHolidayRepository;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public FacilityHoliday findByIdInScope(CurrentStaff currentStaff, Long patientId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = facilityHolidayRepository.findById(patientId);
        return entity.orElse(null);
    }

    public FacilityHoliday findByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScope(currentStaff, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public FacilityHoliday findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long patientId) {
        var entity = findByIdInScopeOrThrow(currentStaff, patientId);
       /* if (Boolean.FALSE.equals(entity.getAc())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }
}
