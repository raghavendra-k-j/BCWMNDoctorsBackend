package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.session.models.SessionRole;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffSessionUser;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffSessionService {

    private final RoleRepo roleRepo;
    private final RolePermissionRepo rolePermissionRepo;



    public StaffSessionUser build(StaffEntity staff) {
        RoleEntity role = roleRepo.findById(staff.getRoleId())
                .orElseThrow(() -> HttpException.unauthorized("Role not found"));

        RoleBase roleBase = new RoleBase(role.getRoleId(),
                role.getType(),
                role.getIsDefault(),
                role.getName()
        );

        // Fetch permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getRoleId());
        List<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toList());

        SessionRole sessionRole = new SessionRole(roleBase, permIds);

        StaffSessionUser user = new StaffSessionUser();
        user.setId(staff.getStaffId());
        user.setFirstName(staff.getFirstName());
        user.setLastName(staff.getLastName());
        user.setEmail(staff.getEmail());
        user.setPhone(staff.getPhone());
        user.setProfilePictureUrl(staff.getProfilePictureUrl());
        user.setSessionRole(sessionRole);
        return user;
    }
}
