package sentia.aryamba.clinic_mgmt.modules.doctormgnt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class DoctorRevenueDTO {
    private Long doctorId;
    private BigDecimal totalRevenue;
}