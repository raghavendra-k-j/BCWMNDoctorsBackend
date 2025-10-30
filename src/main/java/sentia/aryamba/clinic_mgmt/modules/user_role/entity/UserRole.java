package sentia.aryamba.clinic_mgmt.modules.user_role.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = DBConstants.User_Role.TABLE_NAME)
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.User_Role.Columns.ROLE_ID)
    private Integer roleId;

    @Column(name = DBConstants.User_Role.Columns.FACILITY_ID)
    private Integer facilityId;

    @Column(name = DBConstants.User_Role.Columns.BRANCH_ID)
    private Integer branch_id;

    @Column(name = DBConstants.User_Role.Columns.ROLE_NAME, length = 50)
    private String roleName;

    @Column(name = DBConstants.User_Role.Columns.ROLE_DESCRIPTION, length = 100)
    private String role_description;

    @Column(name = DBConstants.User_Role.Columns.IS_ACTIVE)
    private Integer is_active;

    @Column(name = DBConstants.User_Role.Columns.INACTIVATED_AT)
    private LocalDateTime inactivated_at;

    @Column(name = DBConstants.User_Role.Columns.CREATED_BY)
    private Integer created_by;


    @Column(name = DBConstants.User_Role.Columns.CREATED_AT)
    private LocalDateTime created_at;

    @Column(name = DBConstants.User_Role.Columns.UPDATED_BY)
    private Integer updated_by;


    @Column(name = DBConstants.User_Role.Columns.UPDATED_AT)
    private LocalDateTime updated_at;

}
