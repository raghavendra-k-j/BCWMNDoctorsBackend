package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PrescriptionReq {

    private Integer id;

    @NotNull
    private String patientId;

    private Long branchId;

    @NotNull
    private Long doctorId;

    private Integer visitId;
    private String visitType;

    private Integer noteId;
    private Boolean isCurrentMedication;


    private LocalDate visitDate;

    private String medName;
    private String dose;
    private String frequency;

    private String duration;
    private String instructions;
    private String url;

    @JsonProperty(value = "medIntakeTiming")
    private String mealTime;
    private String routeOfAdministration;

}
