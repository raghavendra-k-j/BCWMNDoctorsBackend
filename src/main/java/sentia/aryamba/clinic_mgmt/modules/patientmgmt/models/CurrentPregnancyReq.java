package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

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
    private String patientId;
    private LocalDate lmpDate;
    private LocalDate eddDate;
    private LocalDate scanEDD;
    private String gestationAge;
    private LocalDate endDate;
    private String outCome;
    private String conceptionMode;
}
