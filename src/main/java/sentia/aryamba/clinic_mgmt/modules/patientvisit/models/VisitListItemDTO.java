package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitListItemDTO {

    // Visit History
    private Integer visitId;
    private String consultationMode;
//    private Long doctorId;
private String doctorName;     // instead of doctorId
    private String complaints;
    private String diagnosis;
    private LocalDate followUpDate;
    private LocalDate visitDate;
    private String risks;
    private String visitCategory;


}
