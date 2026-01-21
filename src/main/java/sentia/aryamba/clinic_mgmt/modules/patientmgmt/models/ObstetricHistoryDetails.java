package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.core.util.Json;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.FetusDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ObstetricHistoryDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Integer obstetricHistoryId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;
    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;
    private Integer pregnancyNo;
    private Year pregnancyYear;
    private String pregnancyOutcome;
    private String gestationalAge;
    private String modeOfDelivery;
    private String babyGender;
    private String babyWeight;
    private List<RiskDTO> risks;
    private String remarks;

    private String conceptionMode;
    private Integer fetusCount;
    private List<FetusDTO> fetusDetails;


    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;
}
