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

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityHolidayHelperService {

    private final StaffActorService staffActorService;
    private final FacilityHolidayRepository facilityHolidayRepository;
    private final AppMessageSource ms;


    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public List<FacilityHoliday> findByIdInScope(CurrentStaff currentStaff, Long facilityId,Long branchId,Long transId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = facilityHolidayRepository.findByFacilityIdAndBranchIdAndTransId(facilityId,branchId,transId);
        return entity;
    }

    public List<FacilityHoliday> findByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long branchId,Long transId) {
        var entity = findByIdInScope(currentStaff, facilityId,branchId,transId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public List<FacilityHoliday> findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long branchId,Long transId) {
        var entity = findByIdInScopeOrThrow(currentStaff, facilityId,branchId,transId);
       /* if (Boolean.FALSE.equals(entity.getAc())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }
}
