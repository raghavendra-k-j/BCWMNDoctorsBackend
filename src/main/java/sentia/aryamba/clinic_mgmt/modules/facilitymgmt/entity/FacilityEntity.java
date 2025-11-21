package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = FacilityConst.TBL_FACILITY)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityEntity implements AuditTrackable<FacilityEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = FacilityConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = FacilityConst.COL_FACILITY_CODE, length = FacilityConst.FACILITY_CODE_MAX_LEN)
    private String facilityCode;

    @Column(name = FacilityConst.COL_NAME, nullable = false, length = FacilityConst.NAME_MAX_LEN)
    private String name;

    @Column(name = FacilityConst.COL_TYPE, nullable = false, length = FacilityConst.TYPE_MAX_LEN)
    private String type;

    @Column(name = FacilityConst.COL_LOGO_URL, length = EntityConst.IMAGE_URL_MAX_LEN)
    private String logoUrl;

    @Column(name = FacilityConst.COL_ADDRESS_LINE1, nullable = false, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @Column(name = FacilityConst.COL_ADDRESS_LANDMARK, length = EntityConst.ADDRESS_LANDMARK_MAX_LEN)
    private String addressLandmark;

    @Column(name = FacilityConst.COL_CITY, nullable = false, length = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

    @Column(name = FacilityConst.COL_STATE, nullable = false, length = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

    @Column(name = FacilityConst.COL_PINCODE, nullable = false, length = EntityConst.PINCODE_LEN)
    private String pincode;

    @Column(name = FacilityConst.COL_COUNTRY, nullable = false, length = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @Column(name = FacilityConst.COL_CONTACT_NUMBER, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = FacilityConst.COL_WEBSITE, length = EntityConst.WEBSITE_MAX_LEN)
    private String website;

    @Column(name = FacilityConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isActive == null) isActive = Boolean.TRUE;
        if (activatedAt == null && isActive) activatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public List<AuditValue> getAuditData(FacilityEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return facilityId != null ? facilityId.toString() : null;
    }

    @Override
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
