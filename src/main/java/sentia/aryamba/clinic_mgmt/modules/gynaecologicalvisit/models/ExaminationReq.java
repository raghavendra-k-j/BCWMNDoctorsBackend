package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExaminationReq {

    private Integer visitExaminationId;
    private Integer visitId;
    private String visitType;
    private String patientId;
    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi;
    private Integer pulse;
    private Integer bpSystolic;
    private Integer bpDiastolic;
    private String pallor;
    private String tyroid;
    private String cvs;
    private String breasts;
    private String respiratorySystem;
    private String perAbdomen;
    private String vaginaVulva;
    private String cervix;
    private String uterus;
    private String adnexa;




}
