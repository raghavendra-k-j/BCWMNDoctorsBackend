package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

@Entity
@Table(
        name = FacilityConst.TBL_FACILITY,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = FacilityConst.UK_FACILITY_CODE,
                        columnNames = FacilityConst.COL_CODE
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = FacilityConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = FacilityConst.COL_CODE, length = FacilityConst.CODE_MAX_LEN)
    private String code;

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

    @Column(name = FacilityConst.COL_CONTACT_NUMBER, length = EntityConst.PHONE_MAX_LEN, nullable = false)
    private String contactNumber;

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

    @Column(name = EntityConst.COL_CREATED_BY_ID)
    private Long createdById;

    @Column(name = EntityConst.COL_CREATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String createdByUsername;

    @Column(name = EntityConst.COL_CREATED_AT, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY_ID)
    private Long updatedById;

    @Column(name = EntityConst.COL_UPDATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String updatedByUsername;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isActive == null) isActive = Boolean.TRUE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
