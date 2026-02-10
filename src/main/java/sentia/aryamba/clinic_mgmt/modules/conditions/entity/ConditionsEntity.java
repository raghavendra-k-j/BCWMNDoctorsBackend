package sentia.aryamba.clinic_mgmt.modules.conditions.entity;


import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.conditions.constants.ConditionsConstants;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.constants.MedicalHistoryDataConstants;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = ConditionsConstants.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConditionsEntity  extends AuditableActivatableEntity implements AuditTrackable<ConditionsEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ConditionsConstants.CONDITIONS_ID)
    private Integer conditionId;

    @Column(name = ConditionsConstants.CATEGORY_NAME)
    private String categoryName;

    @Column(name = ConditionsConstants.CONDITION_NAME)
    private String conditionName;

    @Column(name = ConditionsConstants.TYPE)
    private String type;

    @Column(name = ConditionsConstants.APPLICABLEFOR)
    private String applicableFor;

    //#region Status and Audit Fields
    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

   /* @Column(name = ConditionsConstants.CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = ConditionsConstants.UPDATED_BY)
    private String updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;*/
    //#endregion

    //#region Audit and Defaults
   /* @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
        updatedAt = LocalDateTime.now();
    }*/

    @Override
    public List<AuditValue> getAuditData(ConditionsEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);

    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.conditionId.toString();
    }

    @Override
    public String getTableName() {
        return ConditionsConstants.TABLE_NAME;

    }


    @Override
    public ConditionsEntity clone() {
        try {
            return (ConditionsEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}


