package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.ExaminationEntity;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExaminationDetails {

    private Long visitExaminationId;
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


    // ✅ Single Entity → DTO
    public static ExaminationDetails toDetails(ExaminationEntity entity) {
        if (entity == null) return null;

        return ExaminationDetails.builder()
                .visitExaminationId(entity.getVisitExaminationId())
                .visitId(entity.getVisitId())
                .visitType(entity.getVisitType())
                .patientId(entity.getPatientId())

                .height(entity.getExamHeight())
                .weight(entity.getExamWeight())
                .bmi(entity.getExamBmi())

                .pulse(entity.getExamPulse())
                .bpSystolic(entity.getExamBpSystolic())
                .bpDiastolic(entity.getExamBpDiastolic())

                .pallor(entity.getPallor())
                .tyroid(entity.getThyroid())
                .cvs(entity.getCvs())
                .breasts(entity.getBreats())
                .respiratorySystem(entity.getRespiratorySystem())
                .perAbdomen(entity.getPerAbdomen())

                .vaginaVulva(entity.getVaginaVulva())
                .cervix(entity.getCervix())
                .uterus(entity.getUterus())
                .adnexa(entity.getAdnexa())
                .build();
    }
}
