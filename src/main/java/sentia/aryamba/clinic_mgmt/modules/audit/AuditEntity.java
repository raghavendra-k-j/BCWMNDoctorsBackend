package sentia.aryamba.clinic_mgmt.modules.audit;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;

@Entity
@Table(name = AuditConst.TBL_AUDIT)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = AuditConst.COL_ID)
    private Long id;

    @Column(name = AuditConst.COL_ACTION, length = AuditConst.ACTION_MAX_LEN)
    private String action;

    @Column(name = AuditConst.COL_USER_TYPE, length = AuditConst.AUDIT_USERNAME_MAX_LEN)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    @Column(name = AuditConst.COL_USER_NAME, length = AuditConst.AUDIT_USERNAME_MAX_LEN)
    private String userName;

    @Column(name = AuditConst.COL_TBL_NAME, length = AuditConst.TBL_NAME_MAX_LEN)
    private String tableName;

    @Column(name = AuditConst.COL_COLUMN_NAME, length = AuditConst.COLUMN_NAME_MAX_LEN)
    private String columnName;

    @Column(name = AuditConst.COL_RECORD_ID, length = AuditConst.RECORD_ID_MAX_LEN)
    private String recordId;

    @Column(name = AuditConst.COL_OLD_VALUE, columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = AuditConst.COL_NEW_VALUE, columnDefinition = "TEXT")
    private String newValue;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {

        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
