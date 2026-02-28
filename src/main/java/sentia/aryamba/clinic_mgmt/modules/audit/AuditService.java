package sentia.aryamba.clinic_mgmt.modules.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRepo auditRepo;

    public void doAudit(AuditReq req) {
        List<AuditEntity> auditEntities = new ArrayList<>();
        for (AuditValue change : req.getChanges()) {
            AuditEntity audit = new AuditEntity();
            audit.setUserName(req.getUserName());
            audit.setUserType(req.getUserType());
            audit.setTableName(req.getTableName());
            audit.setColumnName(change.getColumnName());
            audit.setRecordId(req.getRecordId());
            audit.setOldValue(change.getOldValue());
            audit.setNewValue(change.getNewValue());
            audit.setCreatedBy(req.getCreatedBy());
            audit.setUpdatedBy(req.getUpdatedBy());
            auditEntities.add(audit);
        }
        auditRepo.saveAll(auditEntities);
    }

    public void doAuditBatch(List<AuditReq> reqList) {
        List<AuditEntity> auditEntities = new ArrayList<>();
        for (AuditReq req : reqList) {
            for (AuditValue change : req.getChanges()) {
                AuditEntity audit = new AuditEntity();
                audit.setUserName(req.getUserName());
                audit.setUserType(req.getUserType());
                audit.setTableName(req.getTableName());
                audit.setColumnName(change.getColumnName());
                audit.setRecordId(req.getRecordId());
                audit.setOldValue(change.getOldValue());
                audit.setNewValue(change.getNewValue());
                auditEntities.add(audit);
            }
        }
        auditRepo.saveAll(auditEntities);
    }

}
