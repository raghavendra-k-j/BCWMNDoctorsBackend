package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrePopulateResponse {

    private String patientId;
    private Integer visitId;
    private Integer menarche;
    private BigDecimal height;
    private Year menopauseYear;
}