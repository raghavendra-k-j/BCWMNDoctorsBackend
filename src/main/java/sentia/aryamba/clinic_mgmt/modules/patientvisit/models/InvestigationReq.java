package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InvestigationReq {

    private Integer id;

    @NotNull
    private String patientId;

    @NotNull
    private Integer doctorId;

    private Integer noteId;
    private LocalDateTime prescribedAt;

    private String test;
    private String scans;
    private String doctorPresUrl;

    private String testUpdatedStatus;
    private String scanUpdatedStatus;
}
