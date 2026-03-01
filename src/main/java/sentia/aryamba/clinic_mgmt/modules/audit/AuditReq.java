package sentia.aryamba.clinic_mgmt.modules.audit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditReq {
    private UserType userType;
    private String userName;
    private String tableName;
    private String recordId;
    private String action;
    private Long createdBy;//27Feb20256 Arpitha
    private Long updatedBy;//27Feb20256 Arpitha
    private List<AuditValue> changes;
}