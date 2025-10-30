package sentia.aryamba.clinic_mgmt.modules.user_role.dto;


import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

public class UserRoleResponseDTO {

    // Entity → DTO
    public static UserRoleDTO toDTO(UserRole userRole) {
        if (userRole == null) return null;

        UserRoleDTO dto = new UserRoleDTO();
        dto.setFacility_id(userRole.getFacilityId());
        dto.setBranch_id(userRole.getBranch_id());
        dto.setRole_id(userRole.getRoleId());
        dto.setRole_name(userRole.getRoleName());
        dto.setRole_description(userRole.getRole_description());
        dto.setIs_active(userRole.getIs_active());
        dto.setInactivated_at(userRole.getInactivated_at());
        dto.setCreated_by(userRole.getCreated_by());
        dto.setCreated_at(userRole.getCreated_at());
        dto.setUpdated_by(userRole.getUpdated_by());
        dto.setUpdated_at(userRole.getUpdated_at());

        return dto;
    }

    // DTO → Entity
    public static UserRole toEntity(UserRoleDTO dto, boolean isCreate) {
        if (dto == null) return null;

        UserRole userRole = new UserRole();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            userRole.setRoleId(dto.getRole_id());
        }else
            userRole.setRoleId(null);
        userRole.setFacilityId(dto.getFacility_id());
        userRole.setBranch_id(dto.getBranch_id());
        userRole.setRoleId(dto.getRole_id());
        userRole.setRoleName(dto.getRole_name());
        userRole.setRole_description(dto.getRole_description());
        userRole.setIs_active(dto.getIs_active());
        userRole.setInactivated_at(dto.getInactivated_at());
        userRole.setCreated_by(dto.getCreated_by());
        userRole.setCreated_at(dto.getCreated_at());
        userRole.setUpdated_by(dto.getUpdated_by());
        userRole.setUpdated_at(dto.getUpdated_at());

        return userRole;
    }
}
