package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.audit.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class AuditHelperService {

    private final AuditService auditService;

    /**
     * Prepares audit request for updates without saving
     * Code Review: COMPLETED
     *
     * @return AuditReq if changes detected, null otherwise
     */
    public <T extends AuditTrackable<T>> AuditReq prepareAuditUpdates(@NotNull T newEntity, @NotNull T oldEntity, CurrentActor actor) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (actor != null) {
                if(actor.getType().isStaff()) {
                    auditReq.setUserName(actor.getId().toString());
                    auditReq.setCreatedBy(actor.getId());//27Feb20256 Arpitha
                    auditReq.setUpdatedBy(actor.getId());//27Feb20256 Arpitha
                }else {

                        auditReq.setUserName(actor.getActorId());
                        //auditReq.setCreatedBy(actor.getActorId()); //TODO - Arpitha - change column type to string
                        //auditReq.setUpdatedBy(actor.getActorId());//TODO - Arpitha - change column type to string
                }
                auditReq.setUserType(actor.getType());

            } else {
                auditReq.setUserName(null);
                auditReq.setUserType(null);
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            return auditReq;
        }
        return null;
    }

    /**
     * @deprecated
     */
    public <T extends AuditTrackable<T>> AuditReq prepareAuditUpdates(T newEntity, T oldEntity, Long userId, UserType userType) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (userId != null && userType != null) {
                auditReq.setUserType(userType);
                auditReq.setUserName(userId.toString());
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            return auditReq;
        }
        return null;
    }

    public <T extends AuditTrackable<T>> AuditReq prepareAuditUpdates(@NotNull T newEntity, @NotNull T oldEntity, UserType userType, String userId) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (userId != null && userType != null) {
                auditReq.setUserType(userType);
                auditReq.setUserName(userId);
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            return auditReq;
        }
        return null;
    }


    /**
     * Audits and saves updates if changes are detected
     */
    public <T extends AuditTrackable<T>> void auditUpdates(@NotNull T newEntity, @NotNull T oldEntity, CurrentActor actor) {
        AuditReq auditReq = prepareAuditUpdates(newEntity, oldEntity, actor);
        if (auditReq != null) {
            auditService.doAudit(auditReq);
        }
    }

    /**
     * Audits and saves updates using userId and userType directly
     *
     * @deprecated
     */
    public <T extends AuditTrackable<T>> void auditUpdates(T newEntity, T oldEntity, Long userId, UserType userType) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (userId != null && userType != null) {
                auditReq.setUserType(userType);
                auditReq.setUserName(userId.toString());
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            auditService.doAudit(auditReq);
        }
    }


    /**
     * Determines changes between new and old entity, and audits updates if changes exist
     * Code Review: COMPLETED
     *
     * @deprecated Use String userId variant instead
     */
    public <T extends AuditTrackable<T>> void auditUpdates(@NotNull T newEntity, @NotNull T oldEntity, UserType userType, Long userId) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (userId != null && userType != null) {
                auditReq.setUserType(userType);
                auditReq.setUserName(userId.toString());
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            auditService.doAudit(auditReq);
        }
    }


    /**
     * Determines changes between new and old entity, and audits updates if changes exist
     * Code Review: COMPLETED
     */
    public <T extends AuditTrackable<T>> void auditUpdates(@NotNull T newEntity, @NotNull T oldEntity, UserType userType, String userId) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            if (userId != null && userType != null) {
                auditReq.setUserType(userType);
                auditReq.setUserName(userId);
            }
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            auditService.doAudit(auditReq);
        }
    }

    /**
     * Audit delete
     * Code Review: COMPLETED
     */
    public <T extends AuditTrackable<T>> void auditDelete(T entity, UserType actorType, String actorId) {
        List<AuditValue> deleteData = entity.getDeleteAuditData();
        if (!CollectionUtils.isEmpty(deleteData)) {
            AuditReq auditReq = new AuditReq();
            if (actorType != null && actorId != null) {
                auditReq.setUserType(actorType);
                auditReq.setUserName(actorId);
            }
            auditReq.setAction(AuditActions.DELETE);
            auditReq.setTableName(entity.getTableName());
            auditReq.setRecordId(entity.getAuditRecordId());
            auditReq.setChanges(deleteData);
            auditService.doAudit(auditReq);
        }
    }


    /**
     * Audits and saves updates for system-initiated actions
     */
    public <T extends AuditTrackable<T>> void auditUpdatesAsSystem(T newEntity, T oldEntity) {
        List<AuditValue> changes = newEntity.getAuditData(oldEntity);
        if (!CollectionUtils.isEmpty(changes)) {
            AuditReq auditReq = new AuditReq();
            auditReq.setUserType(null);
            auditReq.setUserName(null);
            auditReq.setAction(AuditActions.UPDATE);
            auditReq.setTableName(newEntity.getTableName());
            auditReq.setRecordId(newEntity.getAuditRecordId());
            auditReq.setChanges(changes);
            auditService.doAudit(auditReq);
        }
    }

    /**
     * Prepares audit request for delete without saving
     *
     * @return AuditReq if delete audit data exists, null otherwise
     */
    public <T extends AuditTrackable<T>> AuditReq prepareAuditDelete(T entity, CurrentStaff actor) {
        List<AuditValue> deleteData = entity.getDeleteAuditData();
        if (!CollectionUtils.isEmpty(deleteData)) {
            AuditReq auditReq = new AuditReq();
            auditReq.setUserType(actor.getType());
            auditReq.setUserName(actor.getId().toString());
            auditReq.setAction(AuditActions.DELETE);
            auditReq.setTableName(entity.getTableName());
            auditReq.setRecordId(entity.getAuditRecordId());
            auditReq.setChanges(deleteData);
            return auditReq;
        }
        return null;
    }

    public <T extends AuditTrackable<T>> AuditReq prepareAuditDelete(T entity, UserType actorType, String actorId) {
        List<AuditValue> deleteData = entity.getDeleteAuditData();
        if (!CollectionUtils.isEmpty(deleteData)) {
            AuditReq auditReq = new AuditReq();
            auditReq.setUserType(actorType);
            auditReq.setUserName(actorId);
            auditReq.setAction(AuditActions.DELETE);
            auditReq.setTableName(entity.getTableName());
            auditReq.setRecordId(entity.getAuditRecordId());
            auditReq.setChanges(deleteData);
            return auditReq;
        }
        return null;
    }


    /**
     * Audits and saves delete if delete audit data exists
     */
    public <T extends AuditTrackable<T>> void auditDelete(T entity, CurrentStaff actor) {
        AuditReq auditReq = prepareAuditDelete(entity, actor);
        if (auditReq != null) {
            auditService.doAudit(auditReq);
        }
    }


    @SuppressWarnings("unchecked")
    public <T extends Cloneable> T cloneIfEdit(T entity, boolean isEdit) {
        // Only make copy if updating existing record
        if (!isEdit || entity == null) return null;
        try {
            return (T) entity.getClass().getMethod("clone").invoke(entity);
        } catch (Exception e) {
            throw new RuntimeException("Failed to clone entity for audit", e);
        }
    }

    /**
     * Wrapper to directly call audit service
     */
    public void doAudit(AuditReq req) {
        auditService.doAudit(req);
    }

    /**
     * Wrapper to directly call audit service for batch processing
     */
    public void doAuditBatch(List<AuditReq> reqList) {
        auditService.doAuditBatch(reqList);
    }
}