package sentia.aryamba.clinic_mgmt.modules.patientvisits.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VisitsDTO {

    @Schema(description = "Id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer  Id;
    private Integer  visVisitid;
    private String  visWomanId;
    private String  visDocId;
    private String  visDate;
    private String  visTime;
    private String  visStatus;
    private String  visPayment;
    private String  createdBy;
    private String  createdDate;
    private String  updatedBy;
    private String  updatedDate;


}
