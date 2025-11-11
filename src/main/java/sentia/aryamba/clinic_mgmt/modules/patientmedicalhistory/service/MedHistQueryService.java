package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity.MedHistEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.repository.MedHistRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleHelperService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedHistQueryService {

    private final MedHistRepo roleRepo;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final MedHistHelperService roleHelperService;

    public List<MedHistEntity> getMedistById(CurrentStaff actor, String id) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (id == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Fetch Role
        List<MedHistEntity> role = roleRepo
                .findByFacilityIdAndBranchIdAndMedWomanid(actor.getFacilityId(), actor.getBranchId(), id);
                /*.orElseThrow(() -> HttpException.notFound(
                        ms.get(MRoleMgmt.role_not_found_title),
                        ms.get(MRoleMgmt.role_not_found_details)
                ));*/

        // Build Response
//        return roleHelperService.buildRoleDetail(role);
        return role;
    }
}
