package sentia.aryamba.clinic_mgmt.modules.doctormgnt.models;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationFeeInfo {
    private BigDecimal feeAmount;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
}
