package sentia.aryamba.clinic_mgmt.modules.audit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditValue {
    private String columnName;
    private String oldValue;
    private String newValue;
}
