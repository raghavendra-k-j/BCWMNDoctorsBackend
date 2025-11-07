package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.PermissionGroupQueryService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleQueryService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleUpsertService;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleMgmtController {

    private final CurrentStaffService currentStaffService;
    private final RoleQueryService roleQueryService;
    private final RoleUpsertService roleUpsertService;
    private final PermissionGroupQueryService permissionGroupQueryService;

    // Get role details by id
    @GetMapping("/{id}")
    public ResponseEntity<RoleDetail> getById(HttpServletRequest request, @PathVariable("id") Long id) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        RoleDetail res = roleQueryService.getRoleDetailById(staff, id);
        return ResponseEntity.ok(res);
    }

    // Paged, lightweight lookup (id, type, name)
    @PostMapping("/lookup")
    public ResponseEntity<List<RoleBase>> lookup(HttpServletRequest request, @RequestBody(required = false) LookupRolesReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        List<RoleBase> res = roleQueryService.lookupRoles(staff, req);
        return ResponseEntity.ok(res);
    }

    // Paged role listing with extras (totalUsers, createdAt, etc.)
    @PostMapping("/query")
    public ResponseEntity<PagedRes<RoleListItem>> query(HttpServletRequest request, @RequestBody QueryRolesReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        PagedRes<RoleListItem> res = roleQueryService.queryRoles(staff, req);
        return ResponseEntity.ok(res);
    }

    // Create a new role
    @PostMapping
    public ResponseEntity<RoleDetail> create(HttpServletRequest request, @RequestBody UpsertRoleReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        RoleDetail res = roleUpsertService.createRole(staff, req);
        return ResponseEntity.ok(res);
    }

    // Update an existing role
    @PostMapping("/{id}/update")
    public ResponseEntity<RoleDetail> update(HttpServletRequest request, @PathVariable("id") Long id, @RequestBody UpsertRoleReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setId(id);
        RoleDetail res = roleUpsertService.updateRole(staff, req);
        return ResponseEntity.ok(res);
    }

    // Update role active status (activate/deactivate)
    @PostMapping("/{id}/update-status")
    public ResponseEntity<RoleDetail> updateStatus(HttpServletRequest request, @PathVariable("id") Long id, @RequestBody UpdateActivatableReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setId(id);
        RoleDetail res = roleUpsertService.updateActiveStatus(staff, req);
        return ResponseEntity.ok(res);
    }

    // Get permission groups
    @GetMapping("/permission-groups")
    public ResponseEntity<List<PermissionGroup>> getPermissionGroups(@RequestParam(name = "roleType", required = true) String roleTypeStr) {
        RoleType roleType = RoleType.requireFromValue(roleTypeStr);
        List<PermissionGroup> res = permissionGroupQueryService.getPermissionGroups(roleType);
        return ResponseEntity.ok(res);
    }
}
