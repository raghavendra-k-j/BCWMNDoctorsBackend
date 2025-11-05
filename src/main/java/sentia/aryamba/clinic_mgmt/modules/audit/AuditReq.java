package sentia.aryamba.clinic_mgmt.modules.audit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditReq {
    private String userName;
    private String tableName;
    private String recordId;
    private String action;
    private List<AuditValue> changes;
}