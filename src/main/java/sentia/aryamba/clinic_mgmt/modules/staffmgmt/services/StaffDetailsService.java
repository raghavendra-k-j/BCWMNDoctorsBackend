package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;

@Service
@RequiredArgsConstructor
public class StaffDetailsService {

    private final StaffDetailHelper staffDetailHelper;
    private final AppMessageSource ms;

    public StaffDetails getStaffDetailsById(CurrentStaff staff, Long id) {
        if (staff == null) throw HttpException.unauthorized();
        if (id == null) throw HttpException.badRequest(ms.get(MStaffMgmt.staff_id_required));

        StaffDetails staffDetails = staffDetailHelper.buildScopedStaffDetails(
                staff.getFacilityId(),
                staff.getBranchId(),
                id
        );
        if (staffDetails == null) {
            throw HttpException.notFound(
                    ms.get(MStaffMgmt.get_staff_details_failed_title, id),
                    ms.get(MStaffMgmt.get_staff_details_failed_details, id)
            );
        }
        return staffDetails;
    }

}
