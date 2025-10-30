package sentia.aryamba.clinic_mgmt.modules.user_role.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityDTO;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityResponseDto;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;
import sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces.UserRoleCURDService;
import sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces.UserRoleService;

import java.util.List;

@RestController
@RequestMapping("/userrole")
@Tag(name = "User Role", description = "Operations for creating user roles")
public class UserRoleController {


    private final UserRoleCURDService userRoleCURDService;
    private final UserRoleService userRoleService;


    @Autowired
    public UserRoleController(UserRoleCURDService userRoleCURDService, UserRoleService userRoleService) {
        this.userRoleCURDService = userRoleCURDService;
        this.userRoleService = userRoleService;
    }


    //  Create User Role
    @Operation(summary = "Create a new user role")
    @PostMapping
    public ResponseEntity<UserRoleDTO> createUserRole(@Valid @RequestBody UserRoleDTO userRoleDTO) {
        UserRole userRole = UserRoleResponseDTO.toEntity(userRoleDTO, true);
        UserRole saved = userRoleCURDService.createUserRole(userRole);
        return ResponseEntity.ok(UserRoleResponseDTO.toDTO(saved));
    }

    @Operation(summary = "Get all role names")
    @GetMapping("/allrolenames")
    public ResponseEntity<List<UserRoleDTO>> getAllUserRoles() {
        List<UserRole> userRoles = userRoleCURDService.getAllRoleName();
        List<UserRoleDTO> dtos = userRoles.stream()
                .map(UserRoleResponseDTO::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    // Update Facility
    @Operation(summary = "Update role name by role id")
    @PutMapping("/{roleId}")
    public ResponseEntity<UserRoleDTO> updateRoleName(
            @PathVariable Integer roleId,
            @Valid @RequestBody UserRoleDTO userRoleDTO) {
        UserRole userRole = UserRoleResponseDTO.toEntity(userRoleDTO, false);
        userRole.setRoleId(roleId); // set manually from URL
        UserRole updated = userRoleCURDService.updateRoleName(roleId, userRole);
        return ResponseEntity.ok(UserRoleResponseDTO.toDTO(updated));
    }

    // Update Facility
    @Operation(summary = "Update is_active by role id")
    @PutMapping("deactivate/{roleId}")
    public ResponseEntity<UserRoleDTO> updateIfDeactivated(
            @PathVariable Integer roleId,
            @Valid @RequestBody UserRoleDTO userRoleDTO) {
        UserRole userRole = UserRoleResponseDTO.toEntity(userRoleDTO, false);
        userRole.setRoleId(roleId); // set manually from URL
        UserRole updated = userRoleCURDService.updateIfDeactivated(roleId, userRole);
        return ResponseEntity.ok(UserRoleResponseDTO.toDTO(updated));
    }

}
