package sentia.aryamba.clinic_mgmt.modules.facility_branch.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.constants.BranchConst;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Type of facility branch - Clinic or Hospital
 * Code Review: COMPLETED
 */
@Entity
@Table(name = BranchConst.TBL_FACILITY_BRANCH)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BranchEntity implements AuditTrackable<BranchEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = BranchConst.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = BranchConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = BranchConst.COL_TYPE)
    @Convert(converter = BranchTypeConverter.class)
    private BranchType type;

    @Column(name = BranchConst.COL_NAME)
    private String name;

    @Column(name = BranchConst.COL_LOGO)
    private String logo;

    @Column(name = BranchConst.COL_ADDRESS_LINE1)
    private String addressLine1;

    @Column(name = BranchConst.COL_ADDRESS_LANDMARK)
    private String addressLandmark;

    @Column(name = BranchConst.COL_CITY)
    private String city;

    @Column(name = BranchConst.COL_STATE)
    private String state;

    @Column(name = BranchConst.COL_PINCODE)
    private String pincode;

    @Column(name = BranchConst.COL_COUNTRY)
    private String country;

    @Column(name = BranchConst.COL_CONTACT_NUMBER)
    private String contactNumber;

    @Column(name = BranchConst.COL_WEBSITE)
    private String website;

    @Column(name = BranchConst.COL_EMAIL)
    private String email;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    //#region Audit Fields
    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;
    //#endregion

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
        if (activatedAt == null) activatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(BranchEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    @JsonIgnore
    public String getAuditRecordId() {
        return branchId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return BranchConst.TBL_FACILITY_BRANCH;
    }

    @Override
    public BranchEntity clone() {
        try {
            return (BranchEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
