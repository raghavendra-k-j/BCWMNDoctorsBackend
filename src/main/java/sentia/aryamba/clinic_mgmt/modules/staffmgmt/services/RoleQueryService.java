package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.ANCDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.LookUpRolesSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryRolesSpecs;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleQueryService {

    private final RoleRepo roleRepo;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final RoleHelperService roleHelperService;

    public RoleDetail getRoleDetailById(CurrentStaff actor, Long id) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (id == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Fetch Role
        RoleEntity role = roleRepo
                .findByFacilityIdAndBranchIdAndId(actor.getFacilityId(), actor.getBranchId(), id)
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MRoleMgmt.role_not_found_title),
                        ms.get(MRoleMgmt.role_not_found_details)
                ));

        // Build Response
        return roleHelperService.buildRoleDetail(role);
    }

    public List<RoleBase> lookupRoles(CurrentStaff actor, LookupRolesReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) req = new LookupRolesReq();

        // Normalize Page Params to Include All if not provided
        // Build Specs
        LookUpRolesSpecs specs = new LookUpRolesSpecs();
        specs.setSearchQuery(StringUtils.trimToNull(req.getSearchQuery()));
        specs.setFacilityId(actor.getFacilityId());
        specs.setBranchId(actor.getBranchId());
        specs.setIsActive(req.getIsActive());
        specs.setTypes(req.getTypes());

        return roleRepo.lookupRoles(specs);
    }

    public PagedRes<RoleListItem> queryRoles(CurrentStaff staff, QueryRolesReq req) {
        staffAccessService.ensureAuthorized(staff);
        if (req == null) req = new QueryRolesReq();

        req.normalizePageParams();

        QueryRolesSpecs specs = new QueryRolesSpecs();
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());
        specs.setSearchQuery(StringUtils.trimToNull(req.getSearchQuery()));
        specs.setRoleTypes(req.getRoleTypes());
        specs.setFacilityId(staff.getFacilityId());
        specs.setBranchId(staff.getBranchId());
        specs.setIsActive(req.getIsActive());

        PagedDbRes<RoleListItem> dbRes = roleRepo.queryRoles(specs);

        PagedRes<RoleListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(req.getPageNumber());
        res.setPageSize(req.getPageSize());
        return res;
    }


}
