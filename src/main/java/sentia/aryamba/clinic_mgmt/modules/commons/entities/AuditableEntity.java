package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

@MappedSuperclass
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class AuditableEntity extends TimestampEntity {

    @Column(name = EntityConst.COL_CREATED_BY_ID)
    private Long createdBy;

    /*@Column(name = EntityConst.COL_CREATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String createdByUsername;*/

    @Column(name = EntityConst.COL_UPDATED_BY_ID)
    private Long updatedBy;

   /* @Column(name = EntityConst.COL_UPDATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String updatedByUsername;*/

    public void setCreator(Long userId) {
        this.createdBy = userId;
//        this.createdByUsername = username;
    }

    public void setCreatorAndUpdater(Long userId) {
        setCreator(userId);
        setUpdater(userId);
    }

    public void setActor(Long userId, String username) {
        if (this.getCreatedBy() == null) {
            setCreator(userId);
        }
        setUpdater(userId);
    }

    public void setUpdater(Long userId) {
        this.updatedBy = userId;
//        this.updatedByUsername = username;
    }

}
