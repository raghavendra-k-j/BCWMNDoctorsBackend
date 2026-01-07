package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DocNonWorkingDaysDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalHistoryMasterDataServie {


    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final MedicalHistoryMasterDetailHelper docNonWorkingDaysDetailHelper;




    public List<MedicalHistoryMasterDetails> getNonWorkingDaysById(CurrentStaff staff, String category) {
        staffAccessService.ensureAuthorized(staff);
        if (category == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<MedicalHistoryMasterDetails> doctorNonworkingDaysDetailsList = docNonWorkingDaysDetailHelper.buildScopedNonWorkingDaysDetails(

                category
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
