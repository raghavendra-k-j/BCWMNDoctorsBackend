package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.BranchConst;

@Entity
@Table(
        name = BranchConst.TBL_BRANCH,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = BranchConst.UK_FACILITY_BRANCH_FACILITY_CODE,
                        columnNames = { BranchConst.COL_FACILITY_ID, BranchConst.COL_CODE }
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = BranchConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = BranchConst.COL_CODE, unique = true, length = BranchConst.CODE_MAX_LEN)
    private String code;

    @Column(name = BranchConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = BranchConst.COL_NAME, nullable = false, length = BranchConst.NAME_MAX_LEN)
    private String name;

    @Column(name = BranchConst.COL_TYPE, nullable = false, length = BranchConst.TYPE_MAX_LEN)
    private String type;

    @Column(name = BranchConst.COL_LOGO_URL, length = EntityConst.IMAGE_URL_MAX_LEN)
    private String logoUrl;

    @Column(name = BranchConst.COL_ADDRESS_LINE1, nullable = false, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @Column(name = BranchConst.COL_ADDRESS_LANDMARK, length = EntityConst.ADDRESS_LANDMARK_MAX_LEN)
    private String addressLandmark;

    @Column(name = BranchConst.COL_CITY, nullable = false, length = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

    @Column(name = BranchConst.COL_STATE, nullable = false, length = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

    @Column(name = BranchConst.COL_PINCODE, nullable = false, length = EntityConst.PINCODE_LEN)
    private String pincode;

    @Column(name = BranchConst.COL_COUNTRY, nullable = false, length = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @Column(name = BranchConst.COL_CONTACT_NUMBER, length = EntityConst.PHONE_MAX_LEN)
    private String contactNumber;

    @Column(name = BranchConst.COL_WEBSITE, length = EntityConst.WEBSITE_MAX_LEN)
    private String website;

    @Column(name = BranchConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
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
        if (isActive == null) isActive = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
