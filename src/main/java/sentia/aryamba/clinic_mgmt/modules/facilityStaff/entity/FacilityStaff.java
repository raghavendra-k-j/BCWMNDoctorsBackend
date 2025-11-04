package sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.common.db.BaseUser;
import sentia.aryamba.clinic_mgmt.common.db.Gender;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

@Entity
@Getter
@Setter
@Table(name = DBConstants.FacilityStaffTable.TABLE_NAME)
public class FacilityStaff extends BaseUser {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = DBConstants.FacilityStaffTable.Columns.FACILITY_ID,
            nullable = false,
            referencedColumnName = DBConstants.TblFacility.Columns.FACILITY_ID)
    private Facility facilityId;

    @Column(name = DBConstants.FacilityStaffTable.Columns.BRANCH_ID)
    private int branchId;

    @Column(name = DBConstants.FacilityStaffTable.Columns.FIRST_NAME)
    private String firstName;

    @Column(name = DBConstants.FacilityStaffTable.Columns.LAST_NAME)
    private String lastName;

    @Column(name = DBConstants.FacilityStaffTable.Columns.USER_NAME)
    private String userName;

    @Column(name = DBConstants.FacilityStaffTable.Columns.EMAIL)
    private String email;

    @Column(name = DBConstants.FacilityStaffTable.Columns.PHONE)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = DBConstants.FacilityStaffTable.Columns.GENDER)
    private Gender gender;

    @Column(name = DBConstants.FacilityStaffTable.Columns.PASSWORD)
    private String password;

    @Column(name = DBConstants.FacilityStaffTable.Columns.DISPLAY_PROFILE_PICTURE)
    private String displayProfilePic;

    @Column(name = DBConstants.FacilityStaffTable.Columns.PROFILE_PHOTO)
    private String profilePicUrl;

    @Column(name = DBConstants.FacilityStaffTable.Columns.USER_TAC_ACCEPT)
    private Integer userTACAccept;

    // Todo to link the UserRoleMaster to this Column
    @Column(name = DBConstants.FacilityStaffTable.Columns.USER_ROLE)
    private Integer userRole;
}
