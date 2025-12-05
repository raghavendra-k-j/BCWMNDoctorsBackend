package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorNonWorkingDaysService {

    private final StaffAccessService staffAccessService;
    private final DoctorNonWorkingDaysHelperService currentPregnancyHelper;
    private final DoctorNonWorkingDayRepository currentPregnancyRepo;
    private final DocNonWorkingDaysDetailHelper docNonWorkingDaysDetailHelper;
    private final AppMessageSource ms;


    public List<DoctorNonworkingDaysDetails> getPregnancyById(CurrentStaff staff, Long patientId) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patient_id_required));
        }

        List<DoctorNonworkingDaysDetails> pregnancyDetailsList = docNonWorkingDaysDetailHelper.buildScopedPregnancyDetails(

                 staff.getBranchId(),patientId
        );

        if (pregnancyDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MCurrentPregnancy.get_patient_details_failed_title),
                    ms.get(MCurrentPregnancy.get_patient_details_failed_details)
            );
        }

        return pregnancyDetailsList;
    }

}
