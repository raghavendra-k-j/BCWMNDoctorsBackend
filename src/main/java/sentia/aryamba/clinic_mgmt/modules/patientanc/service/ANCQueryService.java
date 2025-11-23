package sentia.aryamba.clinic_mgmt.modules.patientanc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;
import sentia.aryamba.clinic_mgmt.modules.patientanc.repository.ANCRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ANCQueryService {

    private final ANCRepository roleRepo;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final ANCHelperService roleHelperService;

    public List<ANC> getANCDetailById(CurrentStaff actor, String id) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (id == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Fetch Role
        List<ANC> role = roleRepo
                .findByFacilityIdAndBranchIdAndAncWomanid(actor.getFacilityId(), actor.getBranchId(), id);
                /*.orElseThrow(() -> HttpException.notFound(
                        ms.get(MRoleMgmt.role_not_found_title),
                        ms.get(MRoleMgmt.role_not_found_details)
                ));*/

        // Build Response
//        return roleHelperService.buildRoleDetails(role);
        return role;
    }
}
