package sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces;

import org.springframework.data.jpa.repository.Query;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

import java.util.List;

public interface UserRoleCURDService {
    UserRole createUserRole(UserRole userRole);
    @Query
    UserRole getRoleName(String role_name);
    List<UserRole> getAllRoleName();
    UserRole updateRoleName(Integer roleId, UserRole userRole);
    UserRole updateIfDeactivated(Integer roleId, UserRole userRole);




}
