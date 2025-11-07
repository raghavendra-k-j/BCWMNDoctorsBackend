package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.GenderConverter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(
        name = StaffConst.TBL_STAFF,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = StaffConst.UK_FACILITY_STAFF_FAC_CODE,
                        columnNames = {StaffConst.COL_FACILITY_ID, StaffConst.COL_CODE}
                ),
                @UniqueConstraint(
                        name = StaffConst.UK_FACILITY_STAFF_UID,
                        columnNames = StaffConst.COL_UID
                ),
                @UniqueConstraint(
                        name = StaffConst.UK_FACILITY_STAFF_FAC_BRANCH_USERNAME,
                        columnNames = {
                                StaffConst.COL_FACILITY_ID,
                                StaffConst.COL_BRANCH_ID,
                                StaffConst.COL_USERNAME
                        }
                ),
                @UniqueConstraint(
                        name = StaffConst.UK_FACILITY_STAFF_FAC_BRANCH_EMAIL,
                        columnNames = {
                                StaffConst.COL_FACILITY_ID,
                                StaffConst.COL_BRANCH_ID,
                                StaffConst.COL_EMAIL
                        }
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StaffEntity extends AuditableActivatableEntity implements AuditTrackable<StaffEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = StaffConst.COL_CODE, length = StaffConst.CODE_MAX_LEN)
    private String code;

    @Column(name = StaffConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = StaffConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = StaffConst.COL_ROLE_ID, nullable = false)
    private Long roleId;

    @Column(name = StaffConst.COL_UID, nullable = false, length = EntityConst.UID_LEN)
    private String uid;

    @Column(name = StaffConst.COL_USERNAME, nullable = false, length = EntityConst.USERNAME_MAX_LEN)
    private String username;

    @Column(name = StaffConst.COL_FIRST_NAME, nullable = false, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String firstName;

    @Column(name = StaffConst.COL_LAST_NAME, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String lastName;

    @Column(name = StaffConst.COL_EMAIL, nullable = false, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = StaffConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = StaffConst.COL_GENDER, nullable = false, length = 10)
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @JsonIgnore
    @Column(name = StaffConst.COL_PASSWORD_HASH, nullable = false, length = EntityConst.PASSWORD_HASH_MAX_LEN)
    private String passwordHash;

    @Column(name = StaffConst.COL_PROFILE_PICTURE_URL, length = EntityConst.FILE_URL_MAX_LEN)
    private String profilePictureUrl;

    @Column(name = StaffConst.COL_SHOW_PROFILE_PICTURE)
    private Boolean showProfilePicture;

    @JsonIgnore
    @Column(name = StaffConst.COL_USER_TAC_ACCEPT)
    private Boolean userTacAccept;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (userTacAccept == null) userTacAccept = Boolean.TRUE;
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(StaffEntity oldEntity) {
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
        return this.id.toString();
    }

    @Override
    public String getTableName() {
        return StaffConst.TBL_STAFF;
    }

    @Override
    public StaffEntity clone() {
        try {
            return (StaffEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}