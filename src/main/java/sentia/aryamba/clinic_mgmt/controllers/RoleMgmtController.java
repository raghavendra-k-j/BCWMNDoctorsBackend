package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.PermissionGroupQueryService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleQueryService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleUpsertService;

import java.util.List;

@Tag(name = "Role Management")
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleMgmtController {

    private final CurrentActorService currentActorService;
    private final RoleQueryService roleQueryService;
    private final RoleUpsertService roleUpsertService;
    private final PermissionGroupQueryService permissionGroupQueryService;

    //#region Permission Groups

    @Operation(summary = "List Permission Groups")
    @GetMapping("/permission-groups")
    public ResponseEntity<List<PermissionGroup>> listPermissionGroups(@RequestParam(name = "roleType") String roleTypeStr) {
        RoleType roleType = RoleType.requireFromValue(roleTypeStr);
        List<PermissionGroup> res = permissionGroupQueryService.getPermissionGroups(roleType);
        return ResponseEntity.ok(res);
    }

    //#endregion


    //#region Role Lifecycle

    @Operation(summary = "Create Role")
    @PostMapping
    public ResponseEntity<RoleDetails> createRole(HttpServletRequest request, @Valid @RequestBody RoleUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        RoleDetails roleDetails = roleUpsertService.createRole(actor, req);
        return ResponseEntity.ok(roleDetails);
    }

    @Operation(summary = "Update Role")
    @PostMapping("/{roleId}/update")
    public ResponseEntity<RoleDetails> updateRole(HttpServletRequest request, @PathVariable("roleId") Long roleId, @Valid @RequestBody RoleUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setRoleId(roleId);
        RoleDetails roleDetails = roleUpsertService.updateRole(staff, req);
        return ResponseEntity.ok(roleDetails);
    }

    @Operation(summary = "Deactivate Role")
    @PostMapping("/{roleId}/deactivate")
    public ResponseEntity<RoleDetails> deactivateRole(HttpServletRequest request, @PathVariable("roleId") Long roleId, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        RoleDetails res = roleUpsertService.deactivateRole(staff, roleId, req);
        return ResponseEntity.ok(res);
    }

    //#endregion


    //#region Role Queries

    @Operation(summary = "Get Role Details")
    @GetMapping("/{roleId}")
    public ResponseEntity<RoleDetails> getRoleDetails(HttpServletRequest request, @PathVariable("roleId") Long roleId) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        RoleDetails res = roleQueryService.getRoleDetailById(staff, roleId);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Lookup Roles")
    @PostMapping("/lookup")
    public ResponseEntity<List<RoleBase>> lookupRoles(HttpServletRequest request, @RequestBody(required = false) LookupRolesReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<RoleBase> res = roleQueryService.lookupRoles(actor, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Query Roles")
    @PostMapping("/query")
    public ResponseEntity<PagedRes<RoleListItem>> queryRoles(HttpServletRequest request, @RequestBody QueryRolesReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        PagedRes<RoleListItem> res = roleQueryService.queryRoles(staff, req);
        return ResponseEntity.ok(res);
    }

    //#endregion
}
