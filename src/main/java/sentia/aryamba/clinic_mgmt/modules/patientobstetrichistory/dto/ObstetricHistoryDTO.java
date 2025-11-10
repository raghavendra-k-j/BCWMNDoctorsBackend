package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class ObstetricHistoryDTO {

    @Schema(description = "Id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String  Id;
    private String  obsWomanid;
    private String  obsYear;
    private String  obsAntenatal;
    private String  obsModeofDelivery;
    private String  obsSex;
    private String  obsWeight;
    private String  obsRemarks;
    private String  createdBy;
    private LocalDateTime createdAt;
    private String  updatedBy;
    private LocalDateTime  updatedAt;

}
