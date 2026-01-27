package sentia.aryamba.clinic_mgmt.modules.facility_branch.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.constants.MedicalHistoryMasterConstants;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;


@Entity
@Table(name = DBConstants.TblFacility_Branch.TABLE_NAME)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacilityBranch extends AuditableEntity implements AuditTrackable<FacilityBranch>,Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblFacility_Branch.Columns.BRANCH_ID)
    private Long branchId;

    @Column(name = DBConstants.TblFacility_Branch.Columns.FACILITY_ID, nullable = false)
    private Long facilityId;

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
    private Boolean isActive = true;

    @Column(name = DBConstants.DeactivatableColumns.ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = DBConstants.DeactivatableColumns.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = DBConstants.DeactivatableColumns.INACTIVE_REASON)
    private String inactiveReason;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, nullable = false)
    private Long createdBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY)
    private Long updatedBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedAt;

    @Override
    public List<AuditValue> getAuditData(FacilityBranch oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);

    }
    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.branchId.toString();
    }

    @Override
    public String getTableName() {
        return DBConstants.TblFacility_Branch.TABLE_NAME;

    }


    @Override
    public FacilityBranch clone() {
        try {
            return (FacilityBranch) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
        updatedAt = LocalDateTime.now();
    }
}

