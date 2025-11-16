package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorFeeConst;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateDoctorFeeReq {
    private Long doctorId;

    @NotBlank
    @Size(max = DoctorFeeConst.FEE_TYPE_MAX_LEN)
    private String feeType;

    @NotNull
    private BigDecimal amount;

    private Integer displayOrder;
    private Boolean isDefault;
    private Boolean isCustom;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
}
