package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class RoleQueryService {

    private final RoleRepo roleRepo;
    private final StaffAccessService staffAccessService;
    private final RoleHelperService roleHelperService;

    //#region Get Role Details by ID
    public RoleDetails getRoleDetailById(@NotNull CurrentStaff actor, @NotNull Long roleId) {
        // Basic Validation
        staffAccessService.checkPermission(actor, Permissions.ROLE_VIEW);

        // Fetch the Role Entity
        var roleEntity = roleHelperService.findActiveInScopeByIdOrThrow(actor, roleId);

        // Build Response
        return roleHelperService.buildRoleDetails(roleEntity);
    }
    //#endregion


    //#region Query Roles
    public PagedRes<RoleListItem> queryRoles(@NotNull CurrentStaff actor, QueryRolesReq req) {
        // Check Permissions
        staffAccessService.checkPermission(actor, Permissions.ROLE_VIEW);

        // Normalize Request
        if (req == null) req = new QueryRolesReq();
        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        // Add Scope
        req.setFacilityId(actor.getFacilityId());

        // Query Roles
        PagedDbRes<RoleListItem> dbRes = roleRepo.queryRoles(req);

        PagedRes<RoleListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(req.getPageNumber());
        res.setPageSize(req.getPageSize());
        return res;
    }
    //#endregion


    //#region Lookup Roles
    public List<RoleBase> lookupRoles(@NotNull CurrentActor actor, LookupRolesReq req) {
        // Check Permissions
        // TODO: For now allowed to all staffs

        // Normalize Request
        if (req == null) req = new LookupRolesReq();
        StringTrimmer.trimAllStringsToNull(req);

        // Build Specs
        req.setFacilityId(actor.getFacilityId());

        return roleRepo.lookupRoles(req);
    }
    //#endregion


}
