package sentia.aryamba.clinic_mgmt.modules.doctormgnt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class DoctorFeeDTO {

    private Long apptId;
    private String patientName;
    private String hospitalNo;
    private LocalDate aptDate;
    private Long feeCollected;
    private BigDecimal totalAmount;
}