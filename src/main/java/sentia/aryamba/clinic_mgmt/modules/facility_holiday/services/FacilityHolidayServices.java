package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DocNonWorkingDaysDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysHelperService;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityHolidayServices {

    private final StaffAccessService staffAccessService;
    private final FacilityHolidayDetailHelper docNonWorkingDaysDetailHelper;
    private final AppMessageSource ms;

    public List<FacilityHolidayDetails> getNonWorkingDaysById(CurrentStaff staff, Long facilityId) {
        staffAccessService.ensureAuthorized(staff);
        if (facilityId == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<FacilityHolidayDetails> doctorNonworkingDaysDetailsList = docNonWorkingDaysDetailHelper.buildScopedNonWorkingDaysDetails(

                facilityId
        );

        if (doctorNonworkingDaysDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_title),
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_details)
            );
        }

        return doctorNonworkingDaysDetailsList;
    }

}
