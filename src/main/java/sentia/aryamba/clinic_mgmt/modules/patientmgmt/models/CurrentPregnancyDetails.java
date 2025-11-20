package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.CurrentPregnancyConstants;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CurrentPregnancyDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Integer curPregId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer patientPregId;

    private LocalDate lmpDate;
    private LocalDate eddDate;
    private LocalDate scanEDD;
    private LocalDate endDate;
   private String outCome;

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;
}
