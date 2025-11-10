package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LabRecordDTO {

    @Schema(description = "Id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)

    private Integer  Id;
    private Integer  labTestId;
    private String  visWomanId;
    private String  labTestName;
    private String  labDate;
    private String  labConductedByName;
    private String  labSuggestedBy;
    private String  labReportPath;
    private String  labPaymentStatus;
    private String  createdBy;
    private LocalDateTime createdAt;
    private String  updatedBy;
    private LocalDateTime  updatedAt;

}
