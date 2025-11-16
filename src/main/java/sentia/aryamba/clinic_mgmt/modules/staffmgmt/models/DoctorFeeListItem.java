package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorFeeListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long feeId;

    private String feeType;

    private BigDecimal amount;
    private Boolean isCustom;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;

}
