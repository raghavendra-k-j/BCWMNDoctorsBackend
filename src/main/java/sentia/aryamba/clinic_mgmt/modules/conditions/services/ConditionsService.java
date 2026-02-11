package sentia.aryamba.clinic_mgmt.modules.conditions.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.modules.conditions.models.ConditionsDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConditionsService {

    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final ConditionsDetailHelper conditionDetailHelper;


    public List<ConditionsDetails> getConditions(CurrentStaff staff, String applicableFor,String type) {
        staffAccessService.ensureAuthorized(staff);
        if (type == null || applicableFor == null ){
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<ConditionsDetails> conditionsDetailsList = conditionDetailHelper.buildScopedConditionDetails(applicableFor,type);

        if (conditionsDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_title),
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_details)
            );
        }

        return conditionsDetailsList;
    }
}
