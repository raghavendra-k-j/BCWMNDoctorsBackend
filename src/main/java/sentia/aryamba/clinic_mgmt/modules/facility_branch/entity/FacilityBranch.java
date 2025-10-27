package sentia.aryamba.clinic_mgmt.modules.facility_branch.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;


@Entity
@Table(name = DBConstants.TblFacility_Branch.TABLE_NAME)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacilityBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_ID)
    private Integer branchId;

    @Column(name = DBConstants.TblFacility_Branch.Columns.FACILITY_ID, nullable = false)
    private Integer facilityId;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_NAME)
    private String branchName;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_TYPE)
    private String branchType;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_LOGO)
    private String branchLogo;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_ADDRESS_LINE1, nullable = false)
    private String branchAddressLine1;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_ADDRESS_LANDMARK)
    private String branchAddressLandmark;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_CITY, nullable = false)
    private String branchCity;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_STATE, nullable = false)
    private String branchState;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_PINCODE)
    private String branchPincode;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_COUNTRY, nullable = false)
    private String branchCountry;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_CONTACT_NUMBER)
    private String branchContactNumber;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_WEBSITE)
    private String branchWebsite;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_EMAIL)
    private String branchEmail;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_IS_ACTIVE)
    private Boolean branchIsActive = true;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_ACTIVATED_AT)
    private LocalDateTime branchActivatedAt = LocalDateTime.now();

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_INACTIVATED_AT)
    private LocalDateTime branchInactivatedAt;

    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_INACTIVE_REASON)
    private String branchInactiveReason;

    @Column(name = DBConstants.TblFacility_Branch.Columns.CREATED_BY, nullable = false)
    private String createdBy;

    @Column(name = DBConstants.TblFacility_Branch.Columns.CREATED_DATE, updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = DBConstants.TblFacility_Branch.Columns.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.TblFacility_Branch.Columns.UPDATED_DATE)
    private LocalDateTime updatedDate = LocalDateTime.now();
}

