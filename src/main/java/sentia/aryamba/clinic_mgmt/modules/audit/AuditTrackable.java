package sentia.aryamba.clinic_mgmt.modules.audit;

import java.util.List;

public interface AuditTrackable<T> {
    List<AuditValue> getAuditData(T oldEntity);

    List<AuditValue> getDeleteAuditData();

    String getAuditRecordId();

    String getTableName();
}
