package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidaySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.specs.FacilityHolidaySpecs;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.specs.VisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityHolidayServices {

    private final StaffAccessService staffAccessService;
    private final FacilityHolidayDetailHelper docNonWorkingDaysDetailHelper;
    private final AppMessageSource ms;
    private final FacilityHolidayRepository facilityHolidayRepository;

    public List<FacilityHolidayDetails> getFacilityHolidayById(CurrentStaff staff, Long facilityId) {
        staffAccessService.ensureAuthorized(staff);
        if (facilityId == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<FacilityHolidayDetails> facilityHolidayDetailsList = docNonWorkingDaysDetailHelper.buildScopedFacilityHolidayDetails(

                facilityId
        );

        if (facilityHolidayDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MFacilityHoliday.get_faciityholiday_failed_title),
                    ms.get(MFacilityHoliday.get_faciityholiday_failed_details)
            );
        }

        return facilityHolidayDetailsList;
    }


    public List<FacilityHolidayDetails> getFacilityHolidayDetailsById(CurrentStaff staff, Long facilityId,Integer transId) {
        staffAccessService.ensureAuthorized(staff);
        if (facilityId == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<FacilityHolidayDetails> facilityHolidayDetailsList = docNonWorkingDaysDetailHelper.buildScopedFacilityHolidayDetailsById(

                facilityId,transId
        );

        if (facilityHolidayDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MFacilityHoliday.get_faciityholiday_failed_title),
                    ms.get(MFacilityHoliday.get_faciityholiday_failed_details)
            );
        }

        return facilityHolidayDetailsList;
    }


    public Page<FacilityHoliday> searchReports(
            Long patientId,
            FacilityHolidaySearchRequest request
    ) {

        Sort sort = Sort.by(
                request.getSortDirection().equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                request.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort
        );

        Specification<FacilityHoliday> spec =
                FacilityHolidaySpecs.build(patientId, request);

        return facilityHolidayRepository.findAll(spec, pageable);
    }

}
