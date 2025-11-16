package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorFeeDetails {
    private Long feeId;
    private Long doctorId;
    private String feeType;
    private BigDecimal amount;
    private Boolean isCustom;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Integer displayOrder;
    private Boolean isDefault;
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;
}
