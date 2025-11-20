package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CurrentPregnancyReq {

    private Integer patientPregId;
    private Long patientId;
    private LocalDate lmpDate;
    private LocalDate eddDate;
    private LocalDate scanEDD;
    private LocalDate endDate;
    private String outCome;
}
