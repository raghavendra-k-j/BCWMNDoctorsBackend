package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class AuditableEntity {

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void setCreator(Long userId, String username) {
        this.createdById = userId;
        this.createdByUsername = username;
    }

    public void setCreatorAndUpdater(Long userId, String username) {
        setCreator(userId, username);
        setUpdater(userId, username);
    }

    public void setActor(Long userId, String username) {
        if (this.getCreatedById() == null && this.getCreatedByUsername() == null) {
            setCreator(userId, username);
        }
        setUpdater(userId, username);
    }

    public void setUpdater(Long userId, String username) {
        this.updatedById = userId;
        this.updatedByUsername = username;
    }

}
