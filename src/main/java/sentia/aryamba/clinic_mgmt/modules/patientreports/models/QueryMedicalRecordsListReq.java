package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryMedicalRecordsListReq extends PagedReq {
    private String patientId;
    private Long apptId;
}
