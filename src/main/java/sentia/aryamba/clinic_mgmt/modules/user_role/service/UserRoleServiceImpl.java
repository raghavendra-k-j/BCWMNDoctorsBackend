package sentia.aryamba.clinic_mgmt.modules.user_role.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityAlreadyExistsException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.facility.repository.FacilityRepository;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityCRUDService;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;
import sentia.aryamba.clinic_mgmt.modules.user_role.repository.UserRoleRepository;
import sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces.UserRoleCURDService;
import sentia.aryamba.clinic_mgmt.modules.user_role.service.interfaces.UserRoleService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserRoleServiceImpl  implements UserRoleCURDService, UserRoleService {

    @Autowired
    private UserRoleRepository userRoleRepository;


    @Override
    public UserRole createUserRole(UserRole userRole) {
        return userRoleRepository.save(userRole);
    }

    @Override
    public UserRole getRoleName(String role_name) {
        return null;
    }

    @Override
    public List<UserRole> getAllRoleName() {
        return userRoleRepository.findAll();
    }

    @Override
    public UserRole updateRoleName(Integer roleId, UserRole userRole) {
        UserRole existing = userRoleRepository.findById(String.valueOf(roleId))
                .orElseThrow(() -> new FacilityException(""+roleId));

        existing.setRoleName(userRole.getRoleName());
        return userRoleRepository.save(existing);
    }


    @Override
    public UserRole updateIfDeactivated(Integer roleId, UserRole userRole) {
        UserRole existing = userRoleRepository.findById(String.valueOf(roleId))
                .orElseThrow(() -> new FacilityException(""+roleId));

        existing.setIs_active(userRole.getIs_active());
        return userRoleRepository.save(existing);
    }


    @Override
    public Page<Facility> searchFacilities(FacilitySearchRequest request) {
        return null;
    }



}
