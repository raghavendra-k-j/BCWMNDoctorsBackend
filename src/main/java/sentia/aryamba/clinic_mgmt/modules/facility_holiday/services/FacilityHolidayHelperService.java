package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityHolidayHelperService {

    private final StaffActorService staffActorService;
    private final FacilityHolidayRepository facilityHolidayRepository;
    private final AppMessageSource ms;


  /*  *//**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     *//*
    public FacilityHoliday findByIdInScope(CurrentStaff currentStaff, Long facilityId,Long transId, LocalDate date) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = facilityHolidayRepository.findByFacilityIdAndTransIdAndHolidayDateAndIsActiveTrue(facilityId,transId,date);
        return entity;
    }

    public FacilityHoliday findByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long transId, LocalDate date) {
        var entity = findByIdInScope(currentStaff, facilityId,transId,date);
       *//* if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MFacilityHoliday.get_faciityholiday_failed_title, ms.get(MFacilityHoliday.get_faciityholiday_failed_details)));
            throw HttpException.fromError(error);
        }*//*
        return entity;
    }

    public FacilityHoliday findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long transId, LocalDate date) {
        var entity = findByIdInScopeOrThrow(currentStaff, facilityId,transId,date);
       *//* if (Boolean.FALSE.equals(entity.getAc())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*//*
        return entity;
    }*/


    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public List<FacilityHoliday> findByIdInScope(CurrentStaff currentStaff, Long facilityId, Long transId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = facilityHolidayRepository.findByFacilityIdAndTransIdAndIsActiveTrue(facilityId,transId);
        return entity;
    }

    public List<FacilityHoliday> findByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long transId) {
        var entity = findByIdInScope(currentStaff, facilityId,transId);
       /* if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MFacilityHoliday.get_faciityholiday_failed_title, ms.get(MFacilityHoliday.get_faciityholiday_failed_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }

    public List<FacilityHoliday> findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Long facilityId,Long transId) {
        var entity = findByIdInScopeOrThrow(currentStaff, facilityId,transId);
       /* if (Boolean.FALSE.equals(entity.getAc())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }
}
