package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity;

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
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Entity
@Table(name = FacilityConst.TBL_FACILITY)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FacilityEntity implements AuditTrackable<FacilityEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = FacilityConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = FacilityConst.COL_NAME)
    private String name;

    @Column(name = FacilityConst.COL_BRAND_NAME)
    private String brandName;

    @Column(name = FacilityConst.COL_TYPE)
    @Convert(converter = FacilityTypeConverter.class)
    private FacilityType type;

    @Column(name = FacilityConst.COL_LOGO)
    private String logo;

    @Column(name = FacilityConst.COL_ADDRESS_LINE1)
    private String addressLine1;

    @Column(name = FacilityConst.COL_ADDRESS_LANDMARK)
    private String addressLandmark;

    @Column(name = FacilityConst.COL_CITY)
    private String city;

    @Column(name = FacilityConst.COL_STATE)
    private String state;

    @Column(name = FacilityConst.COL_PINCODE)
    private String pincode;

    @Column(name = FacilityConst.COL_COUNTRY)
    private String country;

    @Column(name = FacilityConst.COL_CONTACT_NUMBER)
    private String contactNumber;

    @Column(name = FacilityConst.COL_WEBSITE)
    private String website;

    @Column(name = FacilityConst.COL_EMAIL)
    private String email;

    @Column(name = FacilityConst.COL_ABBREVATION)
    private String abbrevation;

    @Column(name = FacilityConst.COL_PRINTABLE_NAME)
    private String printableName;

    @Column(name = FacilityConst.COL_TELECONSULTATION_PHONE)
    private String teleconsultationPhone;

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
    public List<AuditValue> getAuditData(FacilityEntity oldEntity) {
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
        return facilityId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return FacilityConst.TBL_FACILITY;
    }

    @Override
    public FacilityEntity clone() {
        try {
            return (FacilityEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}